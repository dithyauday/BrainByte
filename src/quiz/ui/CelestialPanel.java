package quiz.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * Themed panel with concave notched corners, double gold borders,
 * subtle astrolabe/circuit background ornaments, and optional gothic arch mode.
 */
public class CelestialPanel extends JPanel {

    private boolean gothicArch;
    private boolean showOrnaments;
    private int cornerNotch;
    private Color panelFill;
    private Color borderOuter;
    private Color borderInner;
    private float ornamentAlpha;

    public CelestialPanel() {
        this(new BorderLayout(), false);
    }

    public CelestialPanel(LayoutManager layout) {
        this(layout, false);
    }

    public CelestialPanel(LayoutManager layout, boolean gothicArch) {
        super(layout);
        this.gothicArch = gothicArch;
        this.showOrnaments = true;
        this.cornerNotch = 14;
        this.panelFill = CelestialTheme.MIDNIGHT_PANEL;
        this.borderOuter = CelestialTheme.CHAMPAGNE_GOLD;
        this.borderInner = CelestialTheme.withAlpha(CelestialTheme.ANTIQUE_BRASS, 140);
        this.ornamentAlpha = 0.10f;
        setOpaque(false);
    }

    public boolean isGothicArch() {
        return gothicArch;
    }

    public void setGothicArch(boolean gothicArch) {
        this.gothicArch = gothicArch;
        repaint();
    }

    public boolean isShowOrnaments() {
        return showOrnaments;
    }

    public void setShowOrnaments(boolean showOrnaments) {
        this.showOrnaments = showOrnaments;
        repaint();
    }

    public int getCornerNotch() {
        return cornerNotch;
    }

    public void setCornerNotch(int cornerNotch) {
        this.cornerNotch = Math.max(6, cornerNotch);
        repaint();
    }

    public Color getPanelFill() {
        return panelFill;
    }

    public void setPanelFill(Color panelFill) {
        this.panelFill = panelFill;
        repaint();
    }

    public void setBorderColors(Color outer, Color inner) {
        this.borderOuter = outer;
        this.borderInner = inner;
        repaint();
    }

    public float getOrnamentAlpha() {
        return ornamentAlpha;
    }

    public void setOrnamentAlpha(float ornamentAlpha) {
        this.ornamentAlpha = Math.max(0f, Math.min(1f, ornamentAlpha));
        repaint();
    }

    @Override
    public Insets getInsets() {
        // Provide safe padding so content doesn't collide with notched corners/borders
        Insets in = super.getInsets();
        int pad = 10;
        return new Insets(in.top + pad, in.left + pad, in.bottom + pad, in.right + pad);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            CelestialTheme.applyQualityHints(g2);
            int w = getWidth();
            int h = getHeight();

            // Panel fill
            g2.setColor(panelFill);
            g2.fill(OrnamentalPainter.createNotchedRect(0, 0, w, h, cornerNotch));

            // Subtle depth wash
            OrnamentalPainter.paintPanelWash(g2, 0, 0, w, h);

            // Ornaments (kept subtle)
            if (showOrnaments) {
                // Clip to panel shape so ornaments don't bleed outside
                java.awt.Shape oldClip = g2.getClip();
                g2.clip(OrnamentalPainter.createNotchedRect(1, 1, w - 2, h - 2, cornerNotch));
                OrnamentalPainter.drawAstrolabeRings(g2, 0, 0, w, h, ornamentAlpha);
                if (gothicArch) {
                    OrnamentalPainter.drawGothicArch(g2, 0, 0, w, Math.min(h, 260), ornamentAlpha + 0.04f);
                }
                g2.setClip(oldClip);
            }

            // Double hairline border
            OrnamentalPainter.drawDoubleBorder(g2, 2, 2, w - 4, h - 4, 4, Math.max(8, cornerNotch - 4),
                    borderOuter, borderInner);

            // Corner stars (small, tasteful)
            if (showOrnaments) {
                OrnamentalPainter.drawCornerStars(g2, 4, 4, w - 8, h - 8,
                        CelestialTheme.withAlpha(CelestialTheme.CHAMPAGNE_GOLD, 140));
            }

            // Inner edge line for crispness
            g2.setColor(CelestialTheme.withAlpha(CelestialTheme.CHAMPAGNE_GOLD, 35));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(OrnamentalPainter.createNotchedRect(7, 7, w - 14, h - 14, Math.max(6, cornerNotch - 6)));

        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
