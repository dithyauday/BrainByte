package quiz.ui;

import javax.swing.JComponent;
import javax.swing.JProgressBar;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Themed progress bar UI: dark pill gauge with gold border and subtle gear teeth.
 * Used for countdown/timer display.
 */
public class CelestialGaugeUI extends BasicProgressBarUI {

    private Color trackColor = new Color(10, 14, 28);
    private Color fillColor = CelestialTheme.CHAMPAGNE_GOLD;
    private Color fillGlow = CelestialTheme.withAlpha(CelestialTheme.CHAMPAGNE_GOLD, 90);
    private Color borderColor = CelestialTheme.CHAMPAGNE_GOLD;
    private Color textColor = CelestialTheme.STARLIGHT_IVORY;
    private boolean showGearTeeth = true;

    public CelestialGaugeUI() {
    }

    public void setColors(Color trackColor, Color fillColor, Color borderColor, Color textColor) {
        if (trackColor != null) this.trackColor = trackColor;
        if (fillColor != null) this.fillColor = fillColor;
        if (borderColor != null) this.borderColor = borderColor;
        if (textColor != null) this.textColor = textColor;
    }

    public void setShowGearTeeth(boolean showGearTeeth) {
        this.showGearTeeth = showGearTeeth;
    }

    @Override
    protected Dimension getPreferredInnerHorizontal() {
        return new Dimension(180, 18);
    }

    @Override
    protected Dimension getPreferredInnerVertical() {
        return new Dimension(18, 120);
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        if (!(c instanceof JProgressBar)) {
            super.paint(g, c);
            return;
        }
        JProgressBar bar = (JProgressBar) c;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            CelestialTheme.applyQualityHints(g2);
            Insets b = bar.getInsets();
            int x = b.left;
            int y = b.top;
            int w = bar.getWidth() - b.left - b.right;
            int h = bar.getHeight() - b.top - b.bottom;
            if (w <= 0 || h <= 0) return;

            int arc = h;
            // Track
            RoundRectangle2D track = new RoundRectangle2D.Float(x, y, w, h, arc, arc);
            g2.setColor(trackColor);
            g2.fill(track);

            // Inner shadow line
            g2.setColor(new Color(0, 0, 0, 60));
            g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, arc - 2, arc - 2));

            // Fill
            double pct = 0.0;
            int range = bar.getMaximum() - bar.getMinimum();
            if (range > 0) {
                pct = (double) (bar.getValue() - bar.getMinimum()) / (double) range;
            }
            pct = Math.max(0.0, Math.min(1.0, pct));
            int fillW = (int) Math.round((w - 4) * pct);
            if (fillW > 0) {
                // choose fill tint based on percent (green > 40%, gold > 20%, crimson otherwise)
                Color f = fillColor;
                if (pct <= 0.2) {
                    f = CelestialTheme.CRIMSON;
                } else if (pct <= 0.4) {
                    f = new Color(190, 150, 70);
                } else {
                    f = CelestialTheme.EMERALD;
                }
                // Glow underlay
                g2.setColor(CelestialTheme.withAlpha(f, 60));
                g2.fill(new RoundRectangle2D.Float(x + 2, y + 2, fillW, h - 4, arc - 4, arc - 4));
                // Main fill
                g2.setColor(CelestialTheme.withAlpha(f, 200));
                g2.fill(new RoundRectangle2D.Float(x + 2, y + 2, fillW, h - 4, arc - 4, arc - 4));
                // Top sheen
                g2.setColor(new Color(255, 255, 255, 35));
                g2.fill(new RoundRectangle2D.Float(x + 3, y + 3, Math.max(0, fillW - 2), Math.max(2, (h - 4) / 2), arc - 6, arc - 6));
            }

            // Gear teeth along right edge (subtle decorative)
            if (showGearTeeth && w > 60) {
                drawGearTeeth(g2, x, y, w, h);
            }

            // Border
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(borderColor);
            g2.draw(track);

            // Inner border
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(CelestialTheme.withAlpha(borderColor, 70));
            g2.draw(new RoundRectangle2D.Float(x + 3, y + 3, w - 6, h - 6, arc - 6, arc - 6));

            // String / label
            if (bar.isStringPainted()) {
                paintGaugeString(g2, bar, x, y, w, h);
            }
        } finally {
            g2.dispose();
        }
    }

    private void drawGearTeeth(Graphics2D g2, int x, int y, int w, int h) {
        // Decorative gear teeth near right side to suggest clockwork countdown
        int toothW = 4;
        int toothH = Math.max(3, h / 5);
        int rightMargin = 10;
        int count = Math.min(6, (h - 6) / (toothH + 2));
        int startY = y + (h - (count * (toothH + 2) - 2)) / 2;
        g2.setColor(CelestialTheme.withAlpha(CelestialTheme.ANTIQUE_BRASS, 110));
        for (int i = 0; i < count; i++) {
            int ty = startY + i * (toothH + 2);
            g2.fillRect(x + w - rightMargin - toothW, ty, toothW, toothH);
        }
        // Tiny axle dot
        int ax = x + w - rightMargin - toothW - 5;
        int ay = y + h / 2;
        g2.setColor(CelestialTheme.withAlpha(CelestialTheme.CHAMPAGNE_GOLD, 120));
        g2.fillOval(ax - 2, ay - 2, 4, 4);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(ax, ay - 4, ax, ay + 4);
        g2.drawLine(ax - 4, ay, ax + 4, ay);
    }

    private void paintGaugeString(Graphics2D g2, JProgressBar bar, int x, int y, int w, int h) {
        String text = bar.getString();
        if (text == null || text.isEmpty()) return;
        g2.setFont(bar.getFont() != null ? bar.getFont() : CelestialTheme.MONO_BOLD);
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();

        // subtle shadow for readability
        g2.setColor(new Color(0, 0, 0, 160));
        g2.drawString(text, tx + 1, ty + 1);
        g2.setColor(textColor);
        g2.drawString(text, tx, ty);
    }

    /**
     * Convenience: configures a JProgressBar with the theme defaults.
     */
    public static void applyTo(JProgressBar bar) {
        if (bar == null) return;
        bar.setUI(new CelestialGaugeUI());
        bar.setOpaque(false);
        bar.setBorderPainted(false);
        bar.setFont(CelestialTheme.MONO_BOLD);
        bar.setForeground(CelestialTheme.CHAMPAGNE_GOLD);
        bar.setBackground(CelestialTheme.LOG_BG);
        bar.setStringPainted(true);
    }
}
