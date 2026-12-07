package quiz.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Themed undecorated modal dialog shell with concave gold corners and compass emblem.
 */
public final class CelestialDialog {

    private CelestialDialog() {
    }

    public static int showConfirm(Component parent, String title, String message, String okText, String cancelText) {
        final AtomicInteger result = new AtomicInteger(JDialogResult.CANCEL);

        JDialog dialog = createDialog(parent, title);
        CelestialPanel root = new CelestialPanel(new BorderLayout(10, 10), false);
        root.setShowOrnaments(true);
        root.setOrnamentAlpha(0.08f);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        root.add(buildHeader(title, null), BorderLayout.NORTH);

        JTextArea text = createMessageArea(message);
        JScrollPane scroll = new JScrollPane(text);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(420, Math.min(180, 60 + message.length() / 2)));
        root.add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(buildFooterEmblem(), BorderLayout.CENTER);
        south.add(buildButtonRow(dialog, result, okText, cancelText), BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(420, 220));
        dialog.setLocationRelativeTo(parentWindow(parent));
        dialog.setVisible(true);
        return result.get();
    }

    public static void showMessage(Component parent, String title, String message) {
        showMessage(parent, title, message, "Close");
    }

    public static void showMessage(Component parent, String title, String message, String closeText) {
        final AtomicInteger result = new AtomicInteger(JDialogResult.OK);
        JDialog dialog = createDialog(parent, title);
        CelestialPanel root = new CelestialPanel(new BorderLayout(10, 10), false);
        root.setShowOrnaments(true);
        root.setOrnamentAlpha(0.08f);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        root.add(buildHeader(title, null), BorderLayout.NORTH);

        JTextArea text = createMessageArea(message);
        JScrollPane scroll = new JScrollPane(text);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(520, Math.min(320, 90 + Math.min(220, message.length() / 3))));
        root.add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(buildFooterEmblem(), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        buttons.setOpaque(false);
        CelestialButton close = new CelestialButton(closeText);
        close.setVariant(CelestialButton.ButtonVariant.PRIMARY);
        close.addActionListener(e -> {
            result.set(JDialogResult.OK);
            dialog.dispose();
        });
        buttons.add(close);
        south.add(buttons, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(close);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(420, 220));
        dialog.setLocationRelativeTo(parentWindow(parent));
        dialog.setVisible(true);
    }

    /**
     * Shows a custom component in a themed modal dialog.
     * @return result code (OK/CANCEL) based on which button was pressed.
     */
    public static int showCustom(Component parent, String title, JComponent content,
                                 String okText, String cancelText) {
        final AtomicInteger result = new AtomicInteger(JDialogResult.CANCEL);
        JDialog dialog = createDialog(parent, title);
        CelestialPanel root = new CelestialPanel(new BorderLayout(10, 10), false);
        root.setShowOrnaments(true);
        root.setOrnamentAlpha(0.07f);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        root.add(buildHeader(title, null), BorderLayout.NORTH);

        if (content != null) {
            content.setOpaque(false);
            root.add(content, BorderLayout.CENTER);
        }

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(buildFooterEmblem(), BorderLayout.CENTER);
        if (okText != null || cancelText != null) {
            south.add(buildButtonRow(dialog, result, okText, cancelText), BorderLayout.SOUTH);
        }
        root.add(south, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(440, 220));
        dialog.setLocationRelativeTo(parentWindow(parent));
        dialog.setVisible(true);
        return result.get();
    }

    /**
     * Convenience helper for a themed login/connect form.
     * Returns String[]{host, port, username} or null if cancelled.
     */
    public static String[] showLoginForm(Component parent, String title,
                                         String defaultHost, String defaultPort, String defaultUser) {
        JTextField hostField = themedTextField(defaultHost, 16);
        JTextField portField = themedTextField(defaultPort, 8);
        JTextField nameField = themedTextField(defaultUser, 14);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gc, 0, "Server Host / IP", hostField,
                new NetworkIconPainter(NetworkIconPainter.IconType.INTERNET_GLOBE, 20, NetworkIconPainter.Status.NORMAL));
        addFormRow(form, gc, 1, "Port", portField,
                new NetworkIconPainter(NetworkIconPainter.IconType.TCP_SOCKET, 20, NetworkIconPainter.Status.NORMAL));
        addFormRow(form, gc, 2, "Username", nameField,
                new NetworkIconPainter(NetworkIconPainter.IconType.SERVER_NODE, 20, NetworkIconPainter.Status.NORMAL));

        int res = showCustom(parent, title, form, "Connect", "Cancel");
        if (res == JDialogResult.OK) {
            return new String[]{
                    hostField.getText().trim(),
                    portField.getText().trim(),
                    nameField.getText().trim()
            };
        }
        return null;
    }

    private static void addFormRow(JPanel form, GridBagConstraints gc, int row, String label, JTextField field,
                                   NetworkIconPainter icon) {
        gc.gridy = row;

        gc.gridx = 0;
        gc.weightx = 0;
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setOpaque(false);
        form.add(iconLabel, gc);

        gc.gridx = 1;
        gc.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(CelestialTheme.BODY_BOLD);
        l.setForeground(CelestialTheme.STARLIGHT_IVORY);
        form.add(l, gc);

        gc.gridx = 2;
        gc.weightx = 1.0;
        form.add(field, gc);
    }

    public static JTextField themedTextField(String value, int columns) {
        JTextField field = new JTextField(value, columns);
        field.setFont(CelestialTheme.MONO_FONT);
        field.setForeground(CelestialTheme.STARLIGHT_IVORY);
        field.setCaretColor(CelestialTheme.CHAMPAGNE_GOLD);
        field.setBackground(CelestialTheme.INPUT_BG);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CelestialTheme.ANTIQUE_BRASS, 1),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
        return field;
    }

    private static JDialog createDialog(Component parent, String title) {
        Window owner = parentWindow(parent);
        JDialog dialog;
        if (owner instanceof Frame) {
            dialog = new JDialog((Frame) owner, title, true);
        } else if (owner instanceof java.awt.Dialog) {
            dialog = new JDialog((java.awt.Dialog) owner, title, true);
        } else {
            dialog = new JDialog((Frame) null, title, true);
        }
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));
        // Allow ESC to close as cancel
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        return dialog;
    }

    private static Window parentWindow(Component parent) {
        if (parent == null) return null;
        if (parent instanceof Window) return (Window) parent;
        return javax.swing.SwingUtilities.getWindowAncestor(parent);
    }

    private static JPanel buildHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(10, 4));
        header.setOpaque(false);

        JLabel icon = new JLabel(new NetworkIconPainter(NetworkIconPainter.IconType.INTERNET_GLOBE, 28, NetworkIconPainter.Status.ACTIVE));
        icon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        header.add(icon, BorderLayout.WEST);

        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        JLabel t = new JLabel(title == null ? "" : title);
        t.setFont(CelestialTheme.TITLE_FONT);
        t.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        titles.add(t, BorderLayout.NORTH);

        if (subtitle != null && !subtitle.trim().isEmpty()) {
            JLabel s = new JLabel(subtitle);
            s.setFont(CelestialTheme.BODY_FONT);
            s.setForeground(CelestialTheme.IVORY_DIM);
            titles.add(s, BorderLayout.SOUTH);
        } else {
            JLabel s = new JLabel("QuizNet Secure Channel");
            s.setFont(CelestialTheme.LABEL_FONT);
            s.setForeground(CelestialTheme.IVORY_DIM);
            titles.add(s, BorderLayout.SOUTH);
        }
        header.add(titles, BorderLayout.CENTER);

        // Decorative star
        JLabel star = new JLabel("\u2726");
        star.setFont(CelestialTheme.HEADING_FONT);
        star.setForeground(CelestialTheme.ANTIQUE_BRASS);
        star.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(star, BorderLayout.EAST);

        return header;
    }

    private static JTextArea createMessageArea(String message) {
        JTextArea text = new JTextArea(message == null ? "" : message);
        text.setFont(CelestialTheme.BODY_FONT);
        text.setForeground(CelestialTheme.STARLIGHT_IVORY);
        text.setOpaque(false);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
        return text;
    }

    private static JPanel buildButtonRow(JDialog dialog, AtomicInteger result, String okText, String cancelText) {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        buttons.setOpaque(false);

        if (cancelText != null) {
            CelestialButton cancel = new CelestialButton(cancelText);
            cancel.setVariant(CelestialButton.ButtonVariant.GHOST);
            cancel.addActionListener(e -> {
                result.set(JDialogResult.CANCEL);
                dialog.dispose();
            });
            buttons.add(cancel);
        }

        if (okText != null) {
            CelestialButton ok = new CelestialButton(okText);
            ok.setVariant(CelestialButton.ButtonVariant.PRIMARY);
            ok.addActionListener(e -> {
                result.set(JDialogResult.OK);
                dialog.dispose();
            });
            buttons.add(ok);
            dialog.getRootPane().setDefaultButton(ok);
        }

        return buttons;
    }

    private static JComponent buildFooterEmblem() {
        return new JComponent() {
            {
                setOpaque(false);
                setPreferredSize(new Dimension(120, 34));
            }

            @Override
            protected void paintComponent(java.awt.Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    CelestialTheme.applyQualityHints(g2);
                    int w = getWidth();
                    int h = getHeight();
                    float cx = w / 2f;
                    float cy = h / 2f + 2;
                    // small gold line wings
                    g2.setColor(CelestialTheme.withAlpha(CelestialTheme.ANTIQUE_BRASS, 140));
                    g2.setStroke(new BasicStroke(1f));
                    g2.draw(new java.awt.geom.Line2D.Float(cx - 55, cy, cx - 16, cy));
                    g2.draw(new java.awt.geom.Line2D.Float(cx + 16, cy, cx + 55, cy));
                    OrnamentalPainter.drawCompassEmblem(g2, cx, cy, 10f, CelestialTheme.CHAMPAGNE_GOLD);
                } finally {
                    g2.dispose();
                }
            }
        };
    }

    /**
     * Simple dialog result codes (mirrors JOptionPane intent without depending on it).
     */
    public static final class JDialogResult {
        public static final int OK = 0;
        public static final int CANCEL = 2;

        private JDialogResult() {
        }
    }
}
