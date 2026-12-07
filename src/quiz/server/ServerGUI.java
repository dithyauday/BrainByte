package quiz.server;

import quiz.db.DatabaseManager;
import quiz.net.ConnectionException;
import quiz.ui.CelestialButton;
import quiz.ui.CelestialDialog;
import quiz.ui.CelestialPanel;
import quiz.ui.CelestialTheme;
import quiz.ui.NetworkIconPainter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;

public class ServerGUI extends JFrame implements QuizServer.ServerLogListener {
    private QuizServer server;
    private JTextField portField;
    private CelestialButton startButton;
    private CelestialButton stopButton;
    private CelestialButton startGameButton;
    private CelestialButton viewLeaderboardButton;
    private CelestialButton loadDatasetButton;
    private JLabel statusLabel;
    private JLabel playerCountLabel;
    private JLabel gameStateLabel;
    private JTextArea logArea;
    private JLabel tcpIconLabel;
    private JLabel wifiIconLabel;
    private JLabel ethernetIconLabel;
    private NetworkIconPainter tcpIcon;
    private NetworkIconPainter wifiIcon;
    private NetworkIconPainter ethernetIcon;
    private Timer pulseTimer;
    private float phase = 0f;

    public ServerGUI() {
        super("BrainByte");
        initUI();
        startPulseTimer();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 650);
        setMinimumSize(new Dimension(980, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(CelestialTheme.OBSIDIAN);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(CelestialTheme.OBSIDIAN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        mainPanel.add(buildTopPanel(), BorderLayout.NORTH);
        mainPanel.add(buildLogPanel(), BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private JPanel buildTopPanel() {
        CelestialPanel top = new CelestialPanel(new BorderLayout(10, 10), false);
        top.setShowOrnaments(true);
        top.setOrnamentAlpha(0.08f);
        top.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // Header row
        JPanel header = new JPanel(new BorderLayout(10, 6));
        header.setOpaque(false);

        JPanel titleBlock = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleBlock.setOpaque(false);
        JLabel serverIcon = new JLabel(new NetworkIconPainter(NetworkIconPainter.IconType.SERVER_NODE, 34, NetworkIconPainter.Status.ACTIVE));
        JLabel title = new JLabel("BrainByte");
        title.setFont(CelestialTheme.HEADING_FONT);
        title.setForeground(CelestialTheme.CHAMPAGNE_GOLD);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);

        titleBlock.add(serverIcon);
        titleBlock.add(titles);

        // Telemetry status icons
        JPanel telemetry = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        telemetry.setOpaque(false);
        tcpIcon = new NetworkIconPainter(NetworkIconPainter.IconType.TCP_SOCKET, 24, NetworkIconPainter.Status.DISCONNECTED);
        ethernetIcon = new NetworkIconPainter(NetworkIconPainter.IconType.ETHERNET_WIRE, 52, NetworkIconPainter.Status.DISCONNECTED);
        wifiIcon = new NetworkIconPainter(NetworkIconPainter.IconType.WIFI_SIGNAL, 24, NetworkIconPainter.Status.DISCONNECTED);
        tcpIconLabel = new JLabel(tcpIcon);
        ethernetIconLabel = new JLabel(ethernetIcon);
        wifiIconLabel = new JLabel(wifiIcon);
        JLabel link = new JLabel("NETWORK LINK");
        link.setFont(CelestialTheme.SMALL_MONO);
        link.setForeground(CelestialTheme.IVORY_DIM);
        telemetry.add(link);
        telemetry.add(tcpIconLabel);
        telemetry.add(ethernetIconLabel);
        telemetry.add(wifiIconLabel);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(telemetry, BorderLayout.EAST);
        top.add(header, BorderLayout.NORTH);

        // Controls + status
        JPanel middle = new JPanel(new BorderLayout(10, 10));
        middle.setOpaque(false);

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controlsPanel.setOpaque(false);

        JLabel portLabel = new JLabel("TCP Port");
        portLabel.setFont(CelestialTheme.BODY_BOLD);
        portLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
        JLabel portIcon = new JLabel(new NetworkIconPainter(NetworkIconPainter.IconType.TCP_SOCKET, 20, NetworkIconPainter.Status.NORMAL));

        portField = new JTextField("5555", 6);
        portField.setFont(CelestialTheme.MONO_BOLD);
        portField.setForeground(CelestialTheme.STARLIGHT_IVORY);
        portField.setBackground(CelestialTheme.INPUT_BG);
        portField.setCaretColor(CelestialTheme.CHAMPAGNE_GOLD);
        portField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CelestialTheme.ANTIQUE_BRASS, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));

        startButton = new CelestialButton("Start Server");
        startButton.setVariant(CelestialButton.ButtonVariant.SUCCESS);
        startButton.setShowStarMedallion(true);

        stopButton = new CelestialButton("Stop Server");
        stopButton.setVariant(CelestialButton.ButtonVariant.DANGER);
        stopButton.setEnabled(false);

        startGameButton = new CelestialButton("Force Start Game");
        startGameButton.setVariant(CelestialButton.ButtonVariant.PRIMARY);
        startGameButton.setEnabled(false);

        viewLeaderboardButton = new CelestialButton("DB Leaderboard",
                new NetworkIconPainter(NetworkIconPainter.IconType.INTERNET_GLOBE, 18, NetworkIconPainter.Status.NORMAL));
        viewLeaderboardButton.setVariant(CelestialButton.ButtonVariant.GHOST);

        loadDatasetButton = new CelestialButton("Load Dataset",
                new NetworkIconPainter(NetworkIconPainter.IconType.SERVER_NODE, 18, NetworkIconPainter.Status.NORMAL));
        loadDatasetButton.setVariant(CelestialButton.ButtonVariant.GHOST);
        loadDatasetButton.setToolTipText("Import questions from a .csv or .txt dataset file");

        controlsPanel.add(portIcon);
        controlsPanel.add(portLabel);
        controlsPanel.add(portField);
        controlsPanel.add(startButton);
        controlsPanel.add(stopButton);
        controlsPanel.add(startGameButton);
        controlsPanel.add(loadDatasetButton);
        controlsPanel.add(viewLeaderboardButton);

        // Status telemetry cards
        JPanel statusGrid = new JPanel(new GridLayout(1, 3, 10, 0));
        statusGrid.setOpaque(false);
        statusLabel = createTelemetryCard(statusGrid, "SERVER STATUS", "OFFLINE", CelestialTheme.CRIMSON);
        playerCountLabel = createTelemetryCard(statusGrid, "CONNECTED PLAYERS", "0", CelestialTheme.CHAMPAGNE_GOLD);
        gameStateLabel = createTelemetryCard(statusGrid, "GAME STATE", "IDLE", CelestialTheme.STARLIGHT_IVORY);

        middle.add(controlsPanel, BorderLayout.NORTH);
        middle.add(statusGrid, BorderLayout.CENTER);
        top.add(middle, BorderLayout.CENTER);

        startButton.addActionListener(e -> handleStartServer());
        stopButton.addActionListener(e -> handleStopServer());
        startGameButton.addActionListener(e -> {
            if (server != null) {
                server.startGameManually();
            }
        });
        loadDatasetButton.addActionListener(e -> handleLoadDataset());
        viewLeaderboardButton.addActionListener(e -> showDatabaseLeaderboard());

        return top;
    }

    private JLabel createTelemetryCard(JPanel parent, String caption, String value, Color valueColor) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setOpaque(true);
        card.setBackground(new Color(12, 16, 32));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 80, 60), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel cap = new JLabel(caption, SwingConstants.CENTER);
        cap.setFont(CelestialTheme.SMALL_MONO);
        cap.setForeground(CelestialTheme.IVORY_DIM);
        JLabel val = new JLabel(value, SwingConstants.CENTER);
        val.setFont(new Font("Consolas", Font.BOLD, 16));
        val.setForeground(valueColor);

        card.add(cap, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        parent.add(card);
        return val;
    }

    private JPanel buildLogPanel() {
        CelestialPanel centerPanel = new CelestialPanel(new BorderLayout(8, 8), false);
        centerPanel.setShowOrnaments(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel logTitle = new JLabel("Live Activity Ledger");
        logTitle.setFont(CelestialTheme.TITLE_FONT);
        logTitle.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        JLabel logSub = new JLabel("Server telemetry, connections, and match events");
        logSub.setFont(CelestialTheme.SMALL_MONO);
        logSub.setForeground(CelestialTheme.IVORY_DIM);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        logTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        logSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(logTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(logSub);
        header.add(titles, BorderLayout.WEST);
        centerPanel.add(header, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(false);
        logArea.setFont(CelestialTheme.MONO_FONT);
        logArea.setBackground(CelestialTheme.LOG_BG);
        logArea.setForeground(CelestialTheme.STARLIGHT_IVORY);
        logArea.setCaretColor(CelestialTheme.CHAMPAGNE_GOLD);
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(CelestialTheme.ANTIQUE_BRASS));
        scrollPane.getViewport().setBackground(CelestialTheme.LOG_BG);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        return centerPanel;
    }
    private void startPulseTimer() {
        pulseTimer = new Timer(140, e -> {
            phase += 0.08f;
            if (phase > 1f) phase -= 1f;
            ethernetIcon.setPhase(phase);
            wifiIcon.setPhase(phase);
            tcpIconLabel.repaint();
            ethernetIconLabel.repaint();
            wifiIconLabel.repaint();
        });
        pulseTimer.start();
    }

    private void setNetworkStatus(boolean running) {
        NetworkIconPainter.Status st = running ? NetworkIconPainter.Status.ACTIVE : NetworkIconPainter.Status.DISCONNECTED;
        tcpIcon.setStatus(st);
        wifiIcon.setStatus(running ? NetworkIconPainter.Status.CONNECTED : NetworkIconPainter.Status.DISCONNECTED);
        ethernetIcon.setStatus(st);
        tcpIconLabel.repaint();
        wifiIconLabel.repaint();
        ethernetIconLabel.repaint();
    }

    private void handleStartServer() {
        try {
            int port = Integer.parseInt(portField.getText().trim());
            server = new QuizServer(port);
            server.setLogListener(this);
            server.startServer();

            startButton.setEnabled(false);
            stopButton.setEnabled(true);
            startGameButton.setEnabled(true);
            portField.setEditable(false);
            portField.setBackground(new Color(18, 24, 38));
            statusLabel.setText("RUNNING (Port " + port + ")");
            statusLabel.setForeground(CelestialTheme.EMERALD);
            setNetworkStatus(true);
        } catch (NumberFormatException ex) {
            CelestialDialog.showMessage(this, "Input Error", "Please enter a valid port number.", "OK");
        } catch (ConnectionException ex) {
            CelestialDialog.showMessage(this, "Server Error", "Error starting server: " + ex.getMessage(), "OK");
        }
    }

    private void handleStopServer() {
        if (server != null) {
            server.stopServer();
            server = null;
        }
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        startGameButton.setEnabled(false);
        portField.setEditable(true);
        portField.setBackground(CelestialTheme.INPUT_BG);
        statusLabel.setText("OFFLINE");
        statusLabel.setForeground(CelestialTheme.CRIMSON);
        gameStateLabel.setText("IDLE");
        gameStateLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
        playerCountLabel.setText("0");
        setNetworkStatus(false);
    }

    private void handleLoadDataset() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Load Quiz Dataset (.csv or .txt)");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(new FileNameExtensionFilter("Quiz Dataset (*.csv, *.txt)", "csv", "txt"));
        chooser.setCurrentDirectory(new File(System.getProperty("user.dir")));

        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();
        if (selectedFile == null) {
            return;
        }

        try {
            int count = DatabaseManager.getInstance().replaceQuestionsFromFile(selectedFile);
            onLog("[DATASET] Loaded " + count + " questions from: " + selectedFile.getName());
            CelestialDialog.showMessage(this,
                    "Dataset Loaded",
                    "Successfully loaded " + count + " questions from:\n" + selectedFile.getName()
                            + "\n\nThe new dataset is now active for the next game.",
                    "OK");
        } catch (Exception ex) {
            onLog("[DATASET] Failed to load dataset: " + ex.getMessage());
            CelestialDialog.showMessage(this,
                    "Dataset Load Failed",
                    "Could not load dataset:\n" + ex.getMessage(),
                    "OK");
        }
    }

    private void showDatabaseLeaderboard() {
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
        JLabel iconLabel = new JLabel(" Database Hall of Records",
                new NetworkIconPainter(NetworkIconPainter.IconType.INTERNET_GLOBE, 24, NetworkIconPainter.Status.ACTIVE),
                SwingConstants.LEFT);
        iconLabel.setFont(CelestialTheme.BODY_BOLD);
        iconLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        wrapper.add(iconLabel, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);

        CelestialDialog.showCustom(this, "Database Leaderboard", wrapper, "Close", null);
    }

    @Override
    public void onLog(final String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    @Override
    public void onPlayerCountChanged(final int count) {
        SwingUtilities.invokeLater(() -> {
            playerCountLabel.setText(String.valueOf(count));
            playerCountLabel.setForeground(count > 0 ? CelestialTheme.EMERALD : CelestialTheme.CHAMPAGNE_GOLD);
        });
    }

    @Override
    public void onGameStateChanged(final String stateName) {
        SwingUtilities.invokeLater(() -> {
            gameStateLabel.setText(stateName);
            if (stateName == null) {
                gameStateLabel.setForeground(CelestialTheme.STARLIGHT_IVORY);
                return;
            }
            String s = stateName.toUpperCase();
            if (s.contains("GAME OVER") || s.contains("STOP")) {
                gameStateLabel.setForeground(new Color(230, 140, 120));
            } else if (s.contains("ROUND") || s.contains("STARTING") || s.contains("RUNNING")) {
                gameStateLabel.setForeground(CelestialTheme.EMERALD);
            } else {
                gameStateLabel.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
            }
        });
    }

    public static void main(String[] args) {
        // Intentionally no system LookAndFeel: custom celestial painting renders cleanly.
        SwingUtilities.invokeLater(() -> {
            ServerGUI gui = new ServerGUI();
            gui.setVisible(true);
        });
    }
}




