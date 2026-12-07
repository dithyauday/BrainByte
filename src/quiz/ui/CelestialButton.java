package quiz.ui;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Themed button with notched/pill silhouette, gold border, hover highlight,
 * optional left icon or star medallion, and semantic state fills.
 */
public class CelestialButton extends JButton {

    public enum ButtonVariant {
        DEFAULT,
        PRIMARY,
        SUCCESS,
        DANGER,
        GHOST
    }

    private ButtonVariant variant = ButtonVariant.DEFAULT;
    private NetworkIconPainter leadingIcon;
    private boolean showStarMedallion;
    private boolean hovered;
    private boolean pressed;
    private boolean selectedState; // for answer-selection visuals
    private boolean correctState;
    private boolean wrongState;

    private Color fillColor = CelestialTheme.withAlpha(CelestialTheme.MIDNIGHT_INDIGO, 220);
    private Color hoverColor = new Color(35, 48, 92, 235);
    private Color pressColor = new Color(20, 28, 58, 245);
    private Color borderColor = CelestialTheme.CHAMPAGNE_GOLD;
    private Color textColor = CelestialTheme.STARLIGHT_IVORY;

    public CelestialButton(String text) {
        super(text);
        init();
    }

    public CelestialButton(String text, NetworkIconPainter icon) {
        super(text);
        this.leadingIcon = icon;
        init();
    }

    private void init() {
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setRolloverEnabled(true);
        setForeground(textColor);
        setFont(CelestialTheme.BUTTON_FONT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(10, 18, 10, 18));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public ButtonVariant getVariant() {
        return variant;
    }

    public void setVariant(ButtonVariant variant) {
        this.variant = variant == null ? ButtonVariant.DEFAULT : variant;
        applyVariantDefaults();
        repaint();
    }

    private void applyVariantDefaults() {
        switch (variant) {
            case PRIMARY:
                fillColor = new Color(35, 45, 90, 235);
                borderColor = CelestialTheme.CHAMPAGNE_GOLD;
                textColor = CelestialTheme.STARLIGHT_IVORY;
                break;
            case SUCCESS:
                fillColor = new Color(40, 90, 65, 235);
                borderColor = new Color(120, 200, 150);
                textColor = CelestialTheme.STARLIGHT_IVORY;
                break;
            case DANGER:
                fillColor = new Color(90, 35, 45, 235);
                borderColor = new Color(220, 120, 130);
                textColor = CelestialTheme.STARLIGHT_IVORY;
                break;
            case GHOST:
                fillColor = new Color(20, 24, 40, 180);
                borderColor = CelestialTheme.ANTIQUE_BRASS;
                textColor = CelestialTheme.CHAMPAGNE_GOLD;
                break;
            case DEFAULT:
            default:
                fillColor = CelestialTheme.withAlpha(CelestialTheme.MIDNIGHT_INDIGO, 220);
                borderColor = CelestialTheme.CHAMPAGNE_GOLD;
                textColor = CelestialTheme.STARLIGHT_IVORY;
                break;
        }
        setForeground(textColor);
    }

    public NetworkIconPainter getLeadingIcon() {
        return leadingIcon;
    }

    public void setLeadingIcon(NetworkIconPainter leadingIcon) {
        this.leadingIcon = leadingIcon;
        revalidate();
        repaint();
    }

    public boolean isShowStarMedallion() {
        return showStarMedallion;
    }

    public void setShowStarMedallion(boolean showStarMedallion) {
        this.showStarMedallion = showStarMedallion;
        revalidate();
        repaint();
    }

    public boolean isSelectedState() {
        return selectedState;
    }

    public void setSelectedState(boolean selectedState) {
        this.selectedState = selectedState;
        repaint();
    }

    public boolean isCorrectState() {
        return correctState;
    }

    public void setCorrectState(boolean correctState) {
        this.correctState = correctState;
        if (correctState) this.wrongState = false;
        repaint();
    }

    public boolean isWrongState() {
        return wrongState;
    }

    public void setWrongState(boolean wrongState) {
        this.wrongState = wrongState;
        if (wrongState) this.correctState = false;
        repaint();
    }

    public void clearAnswerStates() {
        this.selectedState = false;
        this.correctState = false;
        this.wrongState = false;
        repaint();
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setTextColor(Color textColor) {
        this.textColor = textColor;
        setForeground(textColor);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        int iconSpace = (leadingIcon != null || showStarMedallion) ? 28 : 0;
        d.width = Math.max(d.width + iconSpace, 120);
        d.height = Math.max(d.height, 40);
        return d;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            CelestialTheme.applyQualityHints(g2);
            int w = getWidth();
            int h = getHeight();
            int arc = Math.min(h, 28);

            // Determine fill (semantic states take precedence so feedback remains visible when disabled)
            Color bg = fillColor;
            if (correctState) {
                bg = CelestialTheme.CORRECT_FILL;
            } else if (wrongState) {
                bg = CelestialTheme.WRONG_FILL;
            } else if (selectedState) {
                bg = new Color(55, 60, 110, 230);
            } else if (!isEnabled()) {
                bg = new Color(30, 34, 50, 200);
            } else if (pressed) {
                bg = pressColor;
            } else if (hovered) {
                bg = hoverColor;
            }

            // Background
            RoundRectangle2D rr = new RoundRectangle2D.Float(2, 2, w - 4, h - 4, arc, arc);
            g2.setColor(bg);
            g2.fill(rr);

            // Hover/selected glow overlay
            if (isEnabled() && (hovered || selectedState) && !correctState && !wrongState) {
                g2.setColor(hovered ? CelestialTheme.HOVER_GLOW : CelestialTheme.SELECTED_GLOW);
                g2.fill(new RoundRectangle2D.Float(3, 3, w - 6, h - 6, arc - 2, arc - 2));
            }

            // Border
            Color drawBorder = borderColor;
            if (correctState) {
                drawBorder = new Color(120, 210, 150);
            } else if (wrongState) {
                drawBorder = new Color(220, 120, 130);
            } else if (selectedState) {
                drawBorder = CelestialTheme.CHAMPAGNE_GOLD;
            } else if (!isEnabled()) {
                drawBorder = CelestialTheme.withAlpha(CelestialTheme.ANTIQUE_BRASS, 120);
            } else if (hovered) {
                drawBorder = CelestialTheme.CHAMPAGNE_GOLD;
            }
            g2.setStroke(new BasicStroke(1.4f));
            g2.setColor(drawBorder);
            g2.draw(new RoundRectangle2D.Float(2, 2, w - 4, h - 4, arc, arc));

            // Inner hairline
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(CelestialTheme.withAlpha(drawBorder, 70));
            g2.draw(new RoundRectangle2D.Float(5, 5, w - 10, h - 10, arc - 4, arc - 4));

            // Leading icon or star medallion
            int textLeft = 14;
            if (leadingIcon != null) {
                int iconSize = Math.min(leadingIcon.getIconWidth(), h - 14);
                int iy = (h - iconSize) / 2;
                leadingIcon.paintIcon(this, g2, 12, iy);
                textLeft = 12 + iconSize + 8;
            } else if (showStarMedallion) {
                int iconSize = 18;
                int cy = h / 2;
                int cx = 18;
                OrnamentalPainter.drawPolarisStar(g2, cx, cy, 6f,
                        isEnabled() ? CelestialTheme.CHAMPAGNE_GOLD : CelestialTheme.ANTIQUE_BRASS);
                g2.setColor(CelestialTheme.withAlpha(CelestialTheme.CHAMPAGNE_GOLD, 60));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new java.awt.geom.Ellipse2D.Float(cx - 9, cy - 9, 18, 18));
                textLeft = 12 + iconSize + 8;
            }

            // Text
            String text = getText();
            if (text != null && !text.trim().isEmpty()) {
                Color fg = isEnabled() ? textColor : CelestialTheme.withAlpha(CelestialTheme.STARLIGHT_IVORY, 120);
                if (correctState) fg = new Color(210, 255, 225);
                if (wrongState) fg = new Color(255, 215, 220);
                drawWrappedText(g2, text, textLeft, w, h, fg);
            }

        } finally {
            g2.dispose();
        }
        // Do NOT call super.paintComponent(g) because we fully paint the button ourselves
        // (avoids default LAF text/icon painting over our custom visuals).
    }

    private void drawWrappedText(Graphics2D g2, String text, int textLeft, int width, int height, Color fg) {
        Font baseFont = getFont();
        int available = Math.max(20, width - textLeft - 12);
        String normalized = text.replace('\n', ' ').replace('\t', ' ').replaceAll("\\s+", " ").trim();
        if (normalized.isEmpty()) {
            return;
        }

        float baseSize = baseFont.getSize2D();
        List<Float> candidateSizes = new ArrayList<Float>();
        candidateSizes.add(baseSize);
        if (baseSize > 12f) {
            candidateSizes.add(12f);
        }
        if (baseSize > 11f) {
            candidateSizes.add(11f);
        }

        List<String> lines = null;
        Font chosenFont = baseFont;

        for (float size : candidateSizes) {
            Font candidate = baseFont.deriveFont(size);
            FontMetrics metrics = g2.getFontMetrics(candidate);
            List<String> attempt = wrapWords(normalized, metrics, available, 2);
            if (attempt == null) {
                attempt = wrapWords(normalized, metrics, available, 3);
            }
            if (attempt != null) {
                chosenFont = candidate;
                lines = attempt;
                break;
            }
        }

        if (lines == null) {
            chosenFont = baseFont.deriveFont(11f);
            lines = splitToLines(normalized, g2.getFontMetrics(chosenFont), available, 3);
        }
        if (lines == null || lines.isEmpty()) {
            return;
        }

        g2.setFont(chosenFont);
        FontMetrics fm = g2.getFontMetrics();
        int lineHeight = fm.getHeight();
        int totalHeight = lineHeight * lines.size();
        int baseline = (height - totalHeight) / 2 + fm.getAscent();
        g2.setColor(fg);
        boolean centered = leadingIcon == null && !showStarMedallion;

        for (String line : lines) {
            int tx = centered ? Math.max(8, (width - fm.stringWidth(line)) / 2) : textLeft;
            g2.drawString(line, tx, baseline);
            baseline += lineHeight;
        }
    }

    private List<String> wrapWords(String text, FontMetrics fm, int maxWidth, int maxLines) {
        String[] words = text.split("\\s+");
        List<String> lines = new ArrayList<String>();
        StringBuilder current = new StringBuilder();

        for (String word : words) {
            String candidate = current.length() == 0 ? word : current.toString() + " " + word;
            if (fm.stringWidth(candidate) <= maxWidth) {
                current.setLength(0);
                current.append(candidate);
                continue;
            }

            if (current.length() == 0) {
                // A single word is wider than the button; let the character fallback handle it.
                return null;
            }

            lines.add(current.toString());
            current.setLength(0);
            if (lines.size() >= maxLines) {
                return null;
            }
            if (fm.stringWidth(word) > maxWidth) {
                return null;
            }
            current.append(word);
        }

        if (current.length() > 0) {
            if (lines.size() >= maxLines) {
                return null;
            }
            lines.add(current.toString());
        }
        return lines;
    }

    private List<String> splitToLines(String text, FontMetrics fm, int maxWidth, int maxLines) {
        List<String> lines = new ArrayList<String>();
        int start = 0;
        int length = text.length();

        while (start < length && lines.size() < maxLines) {
            int end = start + 1;
            int lastGood = start + 1;
            while (end <= length && fm.stringWidth(text.substring(start, end)) <= maxWidth) {
                lastGood = end;
                end++;
            }

            int breakAt = lastGood;
            int space = text.lastIndexOf(' ', breakAt - 1);
            if (space > start) {
                breakAt = space;
            }

            String line = text.substring(start, breakAt).trim();
            if (!line.isEmpty()) {
                lines.add(line);
            }
            start = breakAt;
            while (start < length && text.charAt(start) == ' ') {
                start++;
            }
        }

        if (start < length && !lines.isEmpty()) {
            int last = lines.size() - 1;
            lines.set(last, (lines.get(last) + " " + text.substring(start).trim()).trim());
        }
        return lines;
    }
}
