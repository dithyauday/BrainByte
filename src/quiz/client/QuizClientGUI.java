package quiz.client;

import quiz.db.DatabaseManager;
import quiz.model.Question;
import quiz.net.ConnectionException;
import quiz.net.GameEvent;
import quiz.net.QuizClientConnection;
import quiz.ui.CelestialButton;
import quiz.ui.CelestialDialog;
import quiz.ui.CelestialGaugeUI;
import quiz.ui.CelestialPanel;
import quiz.ui.CelestialTheme;
import quiz.ui.NetworkIconPainter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

public class QuizClientGUI extends JFrame implements GameEvent {

    private QuizClientConnection connection;
    private String currentUsername;
    private int currentPlayerId;
    private int currentScore;

    private Question currentQuestion;
    private long questionStartTime;
    private int selectedOptionIndex;

    private JLabel titleLabel;
    private JLabel questionNumberLabel;
    private JLabel categoryLabel;
    private JLabel timerLabel;
    private JTextPane questionTextLabel;
    private JLabel playerInfoLabel;
    private JLabel statusFeedbackLabel;
    private JLabel connectionStatusLabel;
    private JLabel explanationLabel;
    private JPanel explanationPanel;

    private CelestialButton[] optionButtons;
    private CelestialButton readyButton;
    private CelestialButton leaderboardButton;

    private DefaultTableModel leaderboardModel;
    private JTable leaderboardTable;
    private JProgressBar timerBar;

    private NetworkIconPainter tcpStatusIcon;
    private NetworkIconPainter wifiStatusIcon;
    private NetworkIconPainter ethernetIcon;
    private JLabel tcpIconLabel;
    private JLabel wifiIconLabel;
    private JLabel ethernetIconLabel;
    private Timer pulseTimer;
    private float pulsePhase = 0f;

    private static final Icon[] TABLE_MEDALS = {
            new MedalIcon(18, 1), new MedalIcon(18, 2), new MedalIcon(18, 3)
    };
    private static final Icon[] LEGEND_MEDALS = {
            new MedalIcon(14, 1), new MedalIcon(14, 2), new MedalIcon(14, 3)
    };

    public QuizClientGUI() {
        super("BrainByte - Player Client");
        this.selectedOptionIndex = -1;
        this.currentScore = 0;
        initUI();
        startPulseTimer();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(CelestialTheme.OBSIDIAN);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setOpaque(true);
        mainPanel.setBackground(CelestialTheme.OBSIDIAN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        mainPanel.add(buildHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(buildCenterPanel(), BorderLayout.CENTER);
        mainPanel.add(buildLeaderboardPanel(), BorderLayout.EAST);
        mainPanel.add(buildSouthPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel buildHeaderPanel() {
        CelestialPanel northPanel = new CelestialPanel(new BorderLayout(12, 8), false);
        northPanel.setShowOrnaments(true);
        northPanel.setOrnamentAlpha(0.08f);
        northPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Left: globe + title
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        JLabel globeLabel = new JLabel(new NetworkIconPainter(NetworkIconPainter.IconType.INTERNET_GLOBE, 34, NetworkIconPainter.Status.ACTIVE));
        globeLabel.setOpaque(false);
        titleLabel = new JLabel("BrainByte");
        titleLabel.setFont(CelestialTheme.HEADING_FONT);
        titleLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        titleRow.add(globeLabel);
        titleRow.add(titleLabel);

        categoryLabel = new JLabel("Category: Waiting in Lobby...");
        categoryLabel.setFont(CelestialTheme.SUBHEADING_FONT);
        categoryLabel.setForeground(CelestialTheme.IVORY_DIM);
        categoryLabel.setBorder(new EmptyBorder(2, 44, 0, 0));

        titleBox.add(titleRow);
        titleBox.add(categoryLabel);

        // Center: connection telemetry + progress
        JPanel centerBox = new JPanel(new BorderLayout(8, 6));
        centerBox.setOpaque(false);

        JPanel telemetryRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        telemetryRow.setOpaque(false);
        tcpStatusIcon = new NetworkIconPainter(NetworkIconPainter.IconType.TCP_SOCKET, 26, NetworkIconPainter.Status.DISCONNECTED);
        wifiStatusIcon = new NetworkIconPainter(NetworkIconPainter.IconType.WIFI_SIGNAL, 26, NetworkIconPainter.Status.DISCONNECTED);
        ethernetIcon = new NetworkIconPainter(NetworkIconPainter.IconType.ETHERNET_WIRE, 58, NetworkIconPainter.Status.DISCONNECTED);
        tcpIconLabel = new JLabel(tcpStatusIcon);
        wifiIconLabel = new JLabel(wifiStatusIcon);
        ethernetIconLabel = new JLabel(ethernetIcon);

        connectionStatusLabel = new JLabel("DISCONNECTED");
        connectionStatusLabel.setFont(CelestialTheme.MONO_BOLD);
        connectionStatusLabel.setForeground(CelestialTheme.CRIMSON);

        JLabel tcpText = new JLabel("TCP LINK");
        tcpText.setFont(CelestialTheme.SMALL_MONO);
        tcpText.setForeground(CelestialTheme.IVORY_DIM);

        telemetryRow.add(tcpText);
        telemetryRow.add(tcpIconLabel);
        telemetryRow.add(ethernetIconLabel);
        telemetryRow.add(wifiIconLabel);
        telemetryRow.add(connectionStatusLabel);

        JPanel progressBox = new JPanel(new BorderLayout(6, 4));
        progressBox.setOpaque(false);
        questionNumberLabel = new JLabel("Question - / -", SwingConstants.CENTER);
        questionNumberLabel.setFont(CelestialTheme.BODY_BOLD);
        questionNumberLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);

        timerBar = new JProgressBar(0, 15);
        timerBar.setValue(15);
        timerBar.setPreferredSize(new Dimension(280, 20));
        CelestialGaugeUI.applyTo(timerBar);
        timerBar.setString("15s remaining");
        progressBox.add(questionNumberLabel, BorderLayout.NORTH);
        progressBox.add(timerBar, BorderLayout.CENTER);

        centerBox.add(telemetryRow, BorderLayout.NORTH);
        centerBox.add(progressBox, BorderLayout.CENTER);

        // Right: timer badge
        JPanel timerPanel = new JPanel(new BorderLayout());
        timerPanel.setOpaque(false);
        timerLabel = new JLabel("15s", SwingConstants.CENTER);
        timerLabel.setPreferredSize(new Dimension(86, 54));
        timerLabel.setOpaque(true);
        timerLabel.setBackground(new Color(18, 24, 48));
        timerLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        timerLabel.setFont(new Font("Consolas", Font.BOLD, 24));
        timerLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CelestialTheme.ANTIQUE_BRASS, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        JLabel timerCaption = new JLabel("COUNTDOWN", SwingConstants.CENTER);
        timerCaption.setFont(CelestialTheme.SMALL_MONO);
        timerCaption.setForeground(CelestialTheme.IVORY_DIM);
        timerPanel.add(timerCaption, BorderLayout.NORTH);
        timerPanel.add(timerLabel, BorderLayout.CENTER);

        northPanel.add(titleBox, BorderLayout.WEST);
        northPanel.add(centerBox, BorderLayout.CENTER);
        northPanel.add(timerPanel, BorderLayout.EAST);
        return northPanel;
    }
    private JPanel buildCenterPanel() {
        CelestialPanel centerPanel = new CelestialPanel(new BorderLayout(12, 14), false);
        centerPanel.setShowOrnaments(true);
        centerPanel.setOrnamentAlpha(0.08f);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Question card
        CelestialPanel questionCard = new CelestialPanel(new BorderLayout(), false);
        questionCard.setShowOrnaments(false);
        questionCard.setPanelFill(new Color(10, 14, 30, 210));
        questionCard.setBorderColors(CelestialTheme.ANTIQUE_BRASS, CelestialTheme.withAlpha(CelestialTheme.CHAMPAGNE_GOLD, 90));
        questionCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel promptLabel = new JLabel("QUESTION TRANSMISSION", SwingConstants.CENTER);
        promptLabel.setFont(CelestialTheme.SMALL_MONO);
        promptLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        questionCard.add(promptLabel, BorderLayout.NORTH);

        questionTextLabel = new JTextPane();
        questionTextLabel.setEditable(false);
        questionTextLabel.setFocusable(false);
        questionTextLabel.setOpaque(false);
        questionTextLabel.setBorder(new EmptyBorder(14, 12, 14, 12));
        questionTextLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        questionTextLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
        questionTextLabel.setPreferredSize(new Dimension(470, 135));
        questionCard.add(questionTextLabel, BorderLayout.CENTER);
        setQuestionDisplayText("Connect to the BrainByte server and press Ready for Match!", 18);

        // Options grid
        JPanel optionsGrid = new JPanel(new GridLayout(2, 2, 14, 14));
        optionsGrid.setOpaque(false);
        optionsGrid.setPreferredSize(new Dimension(560, 170));
        optionsGrid.setBorder(new EmptyBorder(6, 6, 0, 6));

        optionButtons = new CelestialButton[4];
        String[] prefixes = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            final int choiceIndex = i;
            CelestialButton btn = new CelestialButton(prefixes[i] + ": Option");
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            btn.setShowStarMedallion(true);
            btn.setVariant(CelestialButton.ButtonVariant.DEFAULT);
            btn.setEnabled(false);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleOptionSelected(choiceIndex);
                }
            });
            optionButtons[i] = btn;
            optionsGrid.add(btn);
        }

        centerPanel.add(questionCard, BorderLayout.CENTER);

        JPanel explanationBox = new JPanel(new BorderLayout(3, 3));
        explanationBox.setOpaque(true);
        explanationBox.setBackground(new Color(12, 18, 38));
        explanationBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CelestialTheme.ANTIQUE_BRASS, 1),
                new EmptyBorder(8, 12, 8, 12)));
        JLabel explanationTitle = new JLabel("EXPLANATION", SwingConstants.CENTER);
        explanationTitle.setFont(CelestialTheme.SMALL_MONO);
        explanationTitle.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        explanationLabel = new JLabel("", SwingConstants.CENTER);
        explanationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        explanationLabel.setForeground(new Color(214, 197, 158));
        explanationBox.add(explanationTitle, BorderLayout.NORTH);
        explanationBox.add(explanationLabel, BorderLayout.CENTER);
        explanationBox.setVisible(false);
        this.explanationPanel = explanationBox;

        JPanel lowerSection = new JPanel(new BorderLayout(0, 8));
        lowerSection.setOpaque(false);
        lowerSection.add(optionsGrid, BorderLayout.NORTH);
        lowerSection.add(explanationBox, BorderLayout.CENTER);
        centerPanel.add(lowerSection, BorderLayout.SOUTH);
        return centerPanel;
    }

    private JPanel buildLeaderboardPanel() {
        CelestialPanel eastPanel = new CelestialPanel(new BorderLayout(8, 8), true);
        eastPanel.setShowOrnaments(true);
        eastPanel.setOrnamentAlpha(0.10f);
        eastPanel.setPreferredSize(new Dimension(300, 0));
        eastPanel.setBorder(BorderFactory.createEmptyBorder(16, 14, 14, 14));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel star = new JLabel("LIVE RANKINGS", SwingConstants.CENTER);
        star.setAlignmentX(Component.CENTER_ALIGNMENT);
        star.setFont(CelestialTheme.TITLE_FONT);
        star.setForeground(CelestialTheme.CHAMPAGNE_GOLD);

        JLabel sub = new JLabel("Live Score Ledger", SwingConstants.CENTER);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setFont(CelestialTheme.SMALL_MONO);
        sub.setForeground(CelestialTheme.IVORY_DIM);
        sub.setBorder(new EmptyBorder(4, 0, 6, 0));

        header.add(Box.createVerticalStrut(20));
        header.add(star);
        header.add(sub);
        eastPanel.add(header, BorderLayout.NORTH);

        String[] columnNames = {"Rank", "Player", "Score", "Correct"};
        leaderboardModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        leaderboardTable = new JTable(leaderboardModel);
        leaderboardTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        leaderboardTable.setRowHeight(30);
        leaderboardTable.setForeground(CelestialTheme.STARLIGHT_IVORY);
        leaderboardTable.setBackground(new Color(12, 16, 34));
        leaderboardTable.setGridColor(new Color(80, 74, 58, 90));
        leaderboardTable.setShowHorizontalLines(true);
        leaderboardTable.setShowVerticalLines(false);
        leaderboardTable.setFillsViewportHeight(true);
        leaderboardTable.setSelectionBackground(new Color(45, 55, 95));
        leaderboardTable.setSelectionForeground(CelestialTheme.STARLIGHT_IVORY);
        leaderboardTable.setRowSelectionAllowed(false);

        JTableHeader th = leaderboardTable.getTableHeader();
        th.setReorderingAllowed(false);
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(new Color(20, 26, 52));
        th.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        th.setBorder(BorderFactory.createLineBorder(CelestialTheme.ANTIQUE_BRASS));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setIcon(null);
                setIconTextGap(4);
                c.setFont(new Font("Segoe UI", column == 1 ? Font.BOLD : Font.PLAIN, 14));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(12, 16, 34) : new Color(17, 23, 45));
                    c.setForeground(CelestialTheme.STARLIGHT_IVORY);
                }
                setBorder(new EmptyBorder(0, 6, 0, 6));
                if (column == 0) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                    if (row >= 0 && row < TABLE_MEDALS.length) {
                        setText("");
                        setIcon(TABLE_MEDALS[row]);
                        setIconTextGap(0);
                    } else {
                        String v = String.valueOf(value);
                        c.setForeground(CelestialTheme.STARLIGHT_IVORY);
                        setFont(new Font("Segoe UI", Font.BOLD, 14));
                        setText(v);
                    }
                } else if (column == 2) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    c.setForeground(new Color(230, 220, 170));
                } else if (column == 3) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        };
        for (int i = 0; i < leaderboardTable.getColumnCount(); i++) {
            leaderboardTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        leaderboardTable.getColumnModel().getColumn(0).setPreferredWidth(48);
        leaderboardTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        leaderboardTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        leaderboardTable.getColumnModel().getColumn(3).setPreferredWidth(62);

        JScrollPane scrollTable = new JScrollPane(leaderboardTable);
        scrollTable.setBorder(BorderFactory.createLineBorder(new Color(90, 80, 60)));
        scrollTable.getViewport().setBackground(new Color(12, 16, 34));
        scrollTable.setOpaque(false);
        eastPanel.add(scrollTable, BorderLayout.CENTER);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
        legend.setOpaque(false);
        legend.setBorder(new EmptyBorder(4, 0, 0, 0));
        legend.add(createLegendBadge("Gold", LEGEND_MEDALS[0], new Color(255, 215, 100)));
        legend.add(createLegendBadge("Silver", LEGEND_MEDALS[1], new Color(210, 220, 230)));
        legend.add(createLegendBadge("Bronze", LEGEND_MEDALS[2], new Color(205, 150, 90)));
        eastPanel.add(legend, BorderLayout.SOUTH);

        return eastPanel;
    }
    private JPanel buildSouthPanel() {
        CelestialPanel southPanel = new CelestialPanel(new BorderLayout(12, 8), false);
        southPanel.setShowOrnaments(false);
        southPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        // Left: player badge
        JPanel playerBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        playerBadge.setOpaque(false);
        JLabel socketBadge = new JLabel(new NetworkIconPainter(NetworkIconPainter.IconType.TCP_SOCKET, 22, NetworkIconPainter.Status.DISCONNECTED));
        socketBadge.setOpaque(false);
        this.tcpIconLabel.putClientProperty("badgeLabel", socketBadge); // no-op hook, not used

        playerInfoLabel = new JLabel("Player: Not logged in | Score: 0");
        playerInfoLabel.setFont(CelestialTheme.BODY_BOLD);
        playerInfoLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
        playerBadge.add(socketBadge);
        playerBadge.add(playerInfoLabel);

        // Center: status feedback
        statusFeedbackLabel = new JLabel("Connect to the BrainByte server and press Ready for Match!", SwingConstants.CENTER);
        statusFeedbackLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        statusFeedbackLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        statusFeedbackLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 80, 60), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        statusFeedbackLabel.setOpaque(true);
        statusFeedbackLabel.setBackground(new Color(10, 14, 28));

        // Right: actions
        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        actionButtonPanel.setOpaque(false);

        readyButton = new CelestialButton("Ready for Match");
        readyButton.setShowStarMedallion(true);
        readyButton.setVariant(CelestialButton.ButtonVariant.SUCCESS);
        readyButton.setPreferredSize(new Dimension(170, 42));
        readyButton.setEnabled(false);
        readyButton.addActionListener(e -> {
            if (connection != null && connection.isConnected()) {
                connection.sendReady();
                readyButton.setEnabled(false);
                readyButton.setText("Ready!");
                statusFeedbackLabel.setText("You are ready! Waiting for other players or match start...");
                statusFeedbackLabel.setForeground(CelestialTheme.EMERALD);
            }
        });

        leaderboardButton = new CelestialButton("All-Time High Scores",
                new NetworkIconPainter(NetworkIconPainter.IconType.INTERNET_GLOBE, 20, NetworkIconPainter.Status.NORMAL));
        leaderboardButton.setVariant(CelestialButton.ButtonVariant.GHOST);
        leaderboardButton.setPreferredSize(new Dimension(210, 42));
        leaderboardButton.addActionListener(e -> showAllTimeLeaderboard());

        actionButtonPanel.add(readyButton);
        actionButtonPanel.add(leaderboardButton);

        southPanel.add(playerBadge, BorderLayout.WEST);
        southPanel.add(statusFeedbackLabel, BorderLayout.CENTER);
        southPanel.add(actionButtonPanel, BorderLayout.EAST);
        return southPanel;
    }

    private void startPulseTimer() {
        pulseTimer = new Timer(120, e -> {
            pulsePhase += 0.08f;
            if (pulsePhase > 1f) pulsePhase -= 1f;
            ethernetIcon.setPhase(pulsePhase);
            wifiStatusIcon.setPhase(pulsePhase);
            if (ethernetIconLabel != null) ethernetIconLabel.repaint();
            if (wifiIconLabel != null) wifiIconLabel.repaint();
            if (tcpIconLabel != null) tcpIconLabel.repaint();
        });
        pulseTimer.start();
    }

    private void updateConnectionStatus(boolean connected) {
        NetworkIconPainter.Status st = connected ? NetworkIconPainter.Status.CONNECTED : NetworkIconPainter.Status.DISCONNECTED;
        tcpStatusIcon.setStatus(connected ? NetworkIconPainter.Status.ACTIVE : NetworkIconPainter.Status.DISCONNECTED);
        wifiStatusIcon.setStatus(st);
        ethernetIcon.setStatus(connected ? NetworkIconPainter.Status.ACTIVE : NetworkIconPainter.Status.DISCONNECTED);
        connectionStatusLabel.setText(connected ? "CONNECTED" : "DISCONNECTED");
        connectionStatusLabel.setForeground(connected ? CelestialTheme.EMERALD : CelestialTheme.CRIMSON);
        if (tcpIconLabel != null) tcpIconLabel.repaint();
        if (wifiIconLabel != null) wifiIconLabel.repaint();
        if (ethernetIconLabel != null) ethernetIconLabel.repaint();
    }

    public void promptLogin(String defaultHost, int defaultPort) {
        String[] result = CelestialDialog.showLoginForm(
                this,
                "Join BrainByte",
                defaultHost,
                String.valueOf(defaultPort),
                "Player" + (int) (Math.random() * 900 + 100)
        );
        if (result != null) {
            String host = result[0];
            String portStr = result[1];
            String username = result[2];
            if (host.isEmpty() || portStr.isEmpty() || username.isEmpty()) {
                CelestialDialog.showMessage(this, "Input Needed", "Host, port, and username are required.", "OK");
                promptLogin(defaultHost, defaultPort);
                return;
            }
            try {
                int port = Integer.parseInt(portStr.trim());
                connectToServer(host.trim(), port, username.trim());
            } catch (NumberFormatException ex) {
                CelestialDialog.showMessage(this, "Invalid Port", "Please enter a valid numeric port.", "OK");
                promptLogin(defaultHost, defaultPort);
            }
        } else {
            System.exit(0);
        }
    }

    private void connectToServer(String host, int port, String username) {
        statusFeedbackLabel.setText("Connecting to " + host + ":" + port + " ...");
        statusFeedbackLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        updateConnectionStatus(false);
        this.currentUsername = username;

        connection = new QuizClientConnection(host, port, this);
        new Thread(() -> {
            try {
                connection.connect();
                connection.sendLogin(username);
            } catch (ConnectionException ex) {
                SwingUtilities.invokeLater(() -> {
                    updateConnectionStatus(false);
                    statusFeedbackLabel.setText("Connection failed: " + ex.getMessage());
                    statusFeedbackLabel.setForeground(CelestialTheme.CRIMSON);
                    int retry = CelestialDialog.showConfirm(
                            QuizClientGUI.this,
                            "Connection Error",
                            "Failed to connect: " + ex.getMessage() + "\n\nWould you like to try again?",
                            "Retry",
                            "Exit"
                    );
                    if (retry == CelestialDialog.JDialogResult.OK) {
                        promptLogin(host, port);
                    } else {
                        System.exit(0);
                    }
                });
            }
        }).start();
    }

    private void handleOptionSelected(int choiceIndex) {
        if (currentQuestion == null || selectedOptionIndex != -1) return;

        selectedOptionIndex = choiceIndex;
        long timeTaken = System.currentTimeMillis() - questionStartTime;

        optionButtons[choiceIndex].setSelectedState(true);
        optionButtons[choiceIndex].setText((char) ('A' + choiceIndex) + ": "
                + currentQuestion.getOption(choiceIndex) + " (selected)");

        for (CelestialButton btn : optionButtons) {
            btn.setEnabled(false);
        }

        statusFeedbackLabel.setText("Answer submitted (" + (char) ('A' + choiceIndex) + ") in " + String.format("%.1f", (timeTaken / 1000.0)) + "s. Waiting for others...");
        statusFeedbackLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);

        connection.sendAnswer(currentQuestion.getId(), choiceIndex, timeTaken);
    }
    @Override
    public void onConnected(String serverMessage) {
        updateConnectionStatus(true);
        statusFeedbackLabel.setText(serverMessage);
        statusFeedbackLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
    }

    @Override
    public void onLoginSuccess(String username, int playerId) {
        this.currentUsername = username;
        this.currentPlayerId = playerId;
        this.currentScore = 0;
        playerInfoLabel.setText("Player: " + username + " (ID: " + playerId + ") | Score: 0");
        statusFeedbackLabel.setText("Logged in as " + username + ". Press 'Ready for Match' to join the game.");
        statusFeedbackLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        readyButton.setEnabled(true);
        readyButton.setText("Ready for Match");
        readyButton.clearAnswerStates();
        updateConnectionStatus(true);
    }

    @Override
    public void onPlayerJoined(String username, int totalPlayers) {
        statusFeedbackLabel.setText("Player " + username + " joined the lobby. (Total: " + totalPlayers + ")");
        statusFeedbackLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
    }

    @Override
    public void onPlayerLeft(String username, int totalPlayers) {
        statusFeedbackLabel.setText("Player " + username + " left. (Total: " + totalPlayers + ")");
        statusFeedbackLabel.setForeground(new Color(230, 190, 120));
    }

    @Override
    public void onGameStarting(int countdownSeconds) {
        hideExplanation();
        statusFeedbackLabel.setText("Match starting in " + countdownSeconds + " second(s)!");
        statusFeedbackLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        timerLabel.setText(countdownSeconds + "s");
        timerBar.setMaximum(Math.max(1, countdownSeconds));
        timerBar.setValue(countdownSeconds);
        timerBar.setString(countdownSeconds + "s to start");
        readyButton.setEnabled(false);
        readyButton.setText("Ready!");
    }

    @Override
    public void onQuestionReceived(Question question, int questionIndex, int totalQuestions) {
        this.currentQuestion = question;
        this.selectedOptionIndex = -1;
        this.questionStartTime = System.currentTimeMillis();
        hideExplanation();

        questionNumberLabel.setText("Question " + questionIndex + " / " + totalQuestions);
        categoryLabel.setText("Category: " + question.getCategory());
        String questionText = question.getQuestionText();
        setQuestionDisplayText(questionText, resolveQuestionFontSize(questionText));

        int timeLimit = question.getTimeLimitSeconds();
        timerBar.setMaximum(timeLimit);
        timerBar.setValue(timeLimit);
        timerBar.setString(timeLimit + "s remaining");
        timerLabel.setText(timeLimit + "s");
        timerLabel.setBackground(new Color(18, 24, 48));
        timerLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);

        String[] prefixes = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(prefixes[i] + ": " + question.getOption(i));
            optionButtons[i].setEnabled(true);
            optionButtons[i].clearAnswerStates();
            optionButtons[i].setSelectedState(false);
            optionButtons[i].setCorrectState(false);
            optionButtons[i].setWrongState(false);
            optionButtons[i].setToolTipText("Select option " + prefixes[i]);
        }

        statusFeedbackLabel.setText("Choose your answer quickly for maximum points!");
        statusFeedbackLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
    }

    @Override
    public void onRoundTimeTick(int secondsRemaining) {
        timerLabel.setText(secondsRemaining + "s");
        timerBar.setValue(Math.max(0, secondsRemaining));
        timerBar.setString(secondsRemaining + "s remaining");
        if (secondsRemaining <= 3) {
            timerLabel.setBackground(new Color(70, 20, 28));
            timerLabel.setForeground(new Color(255, 170, 170));
            statusFeedbackLabel.setForeground(new Color(255, 190, 170));
        } else {
            timerLabel.setBackground(new Color(18, 24, 48));
            timerLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        }
    }

    @Override
    public void onAnswerResult(boolean correct, int correctOption, int pointsEarned, int totalScore) {
        this.currentScore = totalScore;
        playerInfoLabel.setText("Player: " + currentUsername + " | Score: " + currentScore);

        if (correct) {
            statusFeedbackLabel.setText("Correct! You earned +" + pointsEarned + " points!");
            statusFeedbackLabel.setForeground(CelestialTheme.EMERALD);
        } else {
            statusFeedbackLabel.setText("Incorrect! Correct answer was Option " + (char) ('A' + correctOption) + ".");
            statusFeedbackLabel.setForeground(new Color(230, 120, 130));
        }
        showExplanation(currentQuestion != null ? currentQuestion.getExplanation() : "");
    }

    @Override
    public void onRoundEnded(int correctOption, String roundScores) {
        String[] prefixes = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setEnabled(false);
            optionButtons[i].setSelectedState(false);
            if (i == correctOption) {
                optionButtons[i].setCorrectState(true);
                String base = (currentQuestion != null) ? currentQuestion.getOption(i) : "Option";
                optionButtons[i].setText(prefixes[i] + ": " + base + " (correct)");
            } else if (i == selectedOptionIndex) {
                optionButtons[i].setWrongState(true);
                String base = (currentQuestion != null) ? currentQuestion.getOption(i) : "Option";
                optionButtons[i].setText(prefixes[i] + ": " + base + " (your answer)");
            }
        }
        statusFeedbackLabel.setText("Round over! Next question loading shortly...");
        statusFeedbackLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        showExplanation(currentQuestion != null ? currentQuestion.getExplanation() : "");
    }

    @Override
    public void onLeaderboardUpdated(String leaderboardPayload) {
        leaderboardModel.setRowCount(0);
        if (leaderboardPayload == null || leaderboardPayload.trim().isEmpty()) return;

        String[] entries = leaderboardPayload.split(";");
        int rank = 1;
        for (String entry : entries) {
            String[] tokens = entry.split(":");
            if (tokens.length >= 4) {
                String name = tokens[0];
                String score = tokens[1];
                String correct = tokens[2] + "/" + tokens[3];
                leaderboardModel.addRow(new Object[]{rankBadge(rank), name, score, correct});
                rank++;
            }
        }
    }

    @Override
    public void onGameOver(String summary) {
        hideExplanation();
        statusFeedbackLabel.setText("Game Over! Check final scores on the leaderboard.");
        statusFeedbackLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        setQuestionDisplayText("Match Complete - Final Score: " + currentScore
                + " points. Press Ready for Match to queue for the next game.", 15);
        readyButton.setEnabled(true);
        readyButton.setText("Ready for Match");
        readyButton.clearAnswerStates();

        for (CelestialButton btn : optionButtons) {
            btn.setEnabled(false);
            btn.setText("Option");
            btn.clearAnswerStates();
            btn.setToolTipText(null);
        }

        timerBar.setValue(timerBar.getMaximum());
        timerBar.setString("Match complete");
        timerLabel.setText("0s");

        CelestialDialog.showMessage(this,
                "Match Results",
                "Game Over!\n\nYour Final Score: " + currentScore + " points.\nScores have been saved to the database.",
                "Continue");
    }

    @Override
    public void onSystemMessage(String message) {
        statusFeedbackLabel.setText(message);
        statusFeedbackLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
    }

    @Override
    public void onConnectionError(ConnectionException exception) {
        updateConnectionStatus(false);
        statusFeedbackLabel.setText("Error: " + exception.getMessage());
        statusFeedbackLabel.setForeground(CelestialTheme.CRIMSON);
        CelestialDialog.showMessage(this, "Connection Error", exception.getMessage(), "OK");
    }

    private void showAllTimeLeaderboard() {
        String data = DatabaseManager.getInstance().getGlobalLeaderboardFormatted(10);
        JTextArea area = new JTextArea(data);
        area.setEditable(false);
        area.setOpaque(true);
        area.setBackground(CelestialTheme.LOG_BG);
        area.setForeground(CelestialTheme.STARLIGHT_IVORY);
        area.setCaretColor(CelestialTheme.CHAMPAGNE_GOLD);
        area.setFont(CelestialTheme.MONO_FONT);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(700, 360));
        scroll.setBorder(BorderFactory.createLineBorder(CelestialTheme.ANTIQUE_BRASS));
        scroll.getViewport().setBackground(CelestialTheme.LOG_BG);

        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.setOpaque(false);
        JLabel iconLabel = new JLabel(" Global Hall of Records", new NetworkIconPainter(NetworkIconPainter.IconType.INTERNET_GLOBE, 24, NetworkIconPainter.Status.ACTIVE), SwingConstants.LEFT);
        iconLabel.setFont(CelestialTheme.BODY_BOLD);
        iconLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        wrapper.add(iconLabel, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);

        CelestialDialog.showCustom(this, "All-Time High Scores", wrapper, "Close", null);
    }

    private String rankBadge(int rank) {
        if (rank == 1) return "#1";
        if (rank == 2) return "#2";
        if (rank == 3) return "#3";
        return "#" + rank;
    }

    private JLabel createLegendBadge(String text, Icon icon, Color color) {
        JLabel badge = new JLabel(text, icon, SwingConstants.LEFT);
        badge.setFont(CelestialTheme.SMALL_MONO);
        badge.setForeground(color);
        badge.setIconTextGap(3);
        return badge;
    }

    private static final class MedalIcon implements Icon {
        private final int size;
        private final int rank;
        private final Color light;
        private final Color base;
        private final Color dark;
        private final Color ribbon;
        private final Color engraving;

        MedalIcon(int size, int rank) {
            this.size = size;
            this.rank = rank;
            if (rank == 1) {
                light = new Color(0xFFF4B8);
                base = new Color(0xFFD700);
                dark = new Color(0xD4AF37);
                ribbon = new Color(0xB91C1C);
                engraving = new Color(0x6B4A00);
            } else if (rank == 2) {
                light = new Color(0xF8FAFC);
                base = new Color(0xE2E8F0);
                dark = new Color(0x94A3B8);
                ribbon = new Color(0x2563EB);
                engraving = new Color(0x334155);
            } else {
                light = new Color(0xF3B562);
                base = new Color(0xD97706);
                dark = new Color(0x92400E);
                ribbon = new Color(0x7F1D1D);
                engraving = new Color(0xFFF7ED);
            }
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.translate(x, y);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

                double w = size;
                double h = size;

                Path2D leftRibbon = new Path2D.Double();
                leftRibbon.moveTo(w * 0.18, h * 0.02);
                leftRibbon.lineTo(w * 0.40, h * 0.02);
                leftRibbon.lineTo(w * 0.52, h * 0.50);
                leftRibbon.lineTo(w * 0.35, h * 0.34);
                leftRibbon.closePath();

                Path2D rightRibbon = new Path2D.Double();
                rightRibbon.moveTo(w * 0.60, h * 0.02);
                rightRibbon.lineTo(w * 0.82, h * 0.02);
                rightRibbon.lineTo(w * 0.65, h * 0.34);
                rightRibbon.lineTo(w * 0.48, h * 0.50);
                rightRibbon.closePath();

                g2.setColor(ribbon.darker());
                g2.fill(rightRibbon);
                g2.setColor(ribbon);
                g2.fill(leftRibbon);

                g2.setColor(ribbon.darker().darker());
                g2.setStroke(new BasicStroke(Math.max(0.7f, (float) (size * 0.035))));
                g2.draw(leftRibbon);
                g2.draw(rightRibbon);

                double cx = w / 2.0;
                double cy = h * 0.61;
                double r = w * 0.35;

                g2.setColor(dark.darker());
                g2.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));

                double innerR = r * 0.86;
                RadialGradientPaint sheen = new RadialGradientPaint(
                        new Point2D.Double(cx - innerR * 0.40, cy - innerR * 0.45),
                        (float) (innerR * 1.7),
                        new float[]{0f, 0.55f, 1f},
                        new Color[]{light, base, dark});
                g2.setPaint(sheen);
                g2.fill(new Ellipse2D.Double(cx - innerR, cy - innerR, 2 * innerR, 2 * innerR));

                g2.setColor(new Color(255, 255, 255, 70));
                g2.fill(new Ellipse2D.Double(cx - r * 0.55, cy - r * 0.66, r * 0.72, r * 0.42));

                g2.setColor(dark.darker());
                g2.setStroke(new BasicStroke(Math.max(0.8f, (float) (size * 0.05))));
                g2.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));

                String label = String.valueOf(rank);
                Font medalFont = new Font("SansSerif", Font.BOLD, Math.max(8, Math.round(size * 0.50f)));
                g2.setFont(medalFont);
                int textWidth = g2.getFontMetrics().stringWidth(label);
                int ascent = g2.getFontMetrics().getAscent();
                int descent = g2.getFontMetrics().getDescent();
                float tx = (float) (cx - textWidth / 2.0);
                float ty = (float) (cy + (ascent - descent) / 2.0 - 0.5);

                g2.setColor(new Color(0, 0, 0, 90));
                g2.drawString(label, tx + 0.6f, ty + 0.6f);
                g2.setColor(engraving);
                g2.drawString(label, tx, ty);
            } finally {
                g2.dispose();
            }
        }
    }

    private void setQuestionDisplayText(String text, int fontSize) {
        if (questionTextLabel == null) {
            return;
        }
        String display = (text == null) ? "" : text.trim();
        StyledDocument doc = questionTextLabel.getStyledDocument();
        SimpleAttributeSet attrs = new SimpleAttributeSet();
        StyleConstants.setAlignment(attrs, StyleConstants.ALIGN_CENTER);
        StyleConstants.setFontFamily(attrs, "Segoe UI");
        StyleConstants.setBold(attrs, true);
        StyleConstants.setFontSize(attrs, fontSize);
        StyleConstants.setForeground(attrs, CelestialTheme.STARLIGHT_IVORY);
        try {
            doc.remove(0, doc.getLength());
            doc.insertString(0, display, attrs);
            doc.setParagraphAttributes(0, doc.getLength(), attrs, false);
        } catch (BadLocationException ignored) {
            // The document is always writable here; ignore transient location errors.
        }
        questionTextLabel.setCaretPosition(0);
    }

    private int resolveQuestionFontSize(String text) {
        int length = (text == null) ? 0 : text.length();
        if (length > 130) {
            // 13.5pt requested; StyleConstants stores integer point sizes.
            return 14;
        }
        if (length > 85) {
            return 15;
        }
        return 18;
    }

    private void showExplanation(String explanation) {
        if (explanationPanel == null || explanationLabel == null) {
            return;
        }
        if (explanation == null || explanation.trim().isEmpty()) {
            hideExplanation();
            return;
        }
        String twoLines = toTwoLineHtml(explanation.trim());
        explanationLabel.setText("<html><div style='text-align:center; width:540px; line-height:1.45;'>"
                + twoLines + "</div></html>");
        explanationPanel.setVisible(true);
        explanationPanel.revalidate();
        explanationPanel.repaint();
    }

    private void hideExplanation() {
        if (explanationPanel == null || explanationLabel == null) {
            return;
        }
        explanationLabel.setText("");
        explanationPanel.setVisible(false);
        explanationPanel.revalidate();
        explanationPanel.repaint();
    }

    private String toTwoLineHtml(String explanation) {
        int split = explanation.indexOf(". ");
        if (split >= 0 && split + 2 < explanation.length()) {
            String firstLine = explanation.substring(0, split + 1);
            String secondLine = explanation.substring(split + 2).trim();
            return escapeHtml(firstLine) + "<br>" + escapeHtml(secondLine);
        }
        return escapeHtml(explanation);
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public static void main(String[] args) {
        // Intentionally no system LookAndFeel: custom celestial painting renders cleanly.
        SwingUtilities.invokeLater(() -> {
            QuizClientGUI client = new QuizClientGUI();
            client.setVisible(true);
            client.promptLogin("localhost", 5555);
        });
    }
}
