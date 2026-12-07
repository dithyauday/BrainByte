package quiz.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Decorative painter for celestial/steampunk ornaments.
 * All drawing is subtle and non-intrusive so foreground content remains readable.
 */
public final class OrnamentalPainter {

    private OrnamentalPainter() {
    }

    /**
     * Draws concave (notched) Art Deco corners on a panel border.
     */
    public static void drawNotchedCorners(Graphics2D g2, int x, int y, int w, int h,
                                          int notch, Color color, float strokeWidth) {
        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
        g2.setColor(color);
        int n = Math.max(6, notch);
        // Top-left
        g2.draw(new Line2D.Float(x, y + n, x + n, y + n));
        g2.draw(new Line2D.Float(x + n, y + n, x + n, y));
        // Top-right
        g2.draw(new Line2D.Float(x + w - n, y, x + w - n, y + n));
        g2.draw(new Line2D.Float(x + w - n, y + n, x + w, y + n));
        // Bottom-left
        g2.draw(new Line2D.Float(x, y + h - n, x + n, y + h - n));
        g2.draw(new Line2D.Float(x + n, y + h - n, x + n, y + h));
        // Bottom-right
        g2.draw(new Line2D.Float(x + w - n, y + h, x + w - n, y + h - n));
        g2.draw(new Line2D.Float(x + w - n, y + h - n, x + w, y + h - n));
        g2.setStroke(old);
    }

    /**
     * Draws a double hairline border with optional notched corner accents.
     */
    public static void drawDoubleBorder(Graphics2D g2, int x, int y, int w, int h,
                                        int inset, int notch, Color outer, Color inner) {
        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(1f));
        // Outer
        g2.setColor(outer);
        g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1f, h - 1f, 8, 8));
        // Inner
        g2.setColor(inner);
        g2.draw(new RoundRectangle2D.Float(x + inset + 0.5f, y + inset + 0.5f,
                w - 1f - inset * 2, h - 1f - inset * 2, 6, 6));
        g2.setStroke(old);

        // Notch accents on outer border
        drawNotchedCorners(g2, x + 2, y + 2, w - 4, h - 4, notch, outer, 1f);
    }

    /**
     * Draws a 4-point Polaris star.
     */
    public static void drawPolarisStar(Graphics2D g2, float cx, float cy, float radius, Color color) {
        Path2D star = new Path2D.Float();
        float inner = radius * 0.32f;
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(-90 + i * 45);
            float r = (i % 2 == 0) ? radius : inner;
            float px = cx + (float) (Math.cos(angle) * r);
            float py = cy + (float) (Math.sin(angle) * r);
            if (i == 0) star.moveTo(px, py);
            else star.lineTo(px, py);
        }
        star.closePath();
        g2.setColor(color);
        g2.fill(star);
    }

    /**
     * Draws a small cluster of 4-point stars at common panel positions.
     */
    public static void drawCornerStars(Graphics2D g2, int x, int y, int w, int h, Color color) {
        float r = 5f;
        int pad = 18;
        drawPolarisStar(g2, x + pad, y + pad, r, color);
        drawPolarisStar(g2, x + w - pad, y + pad, r, color);
        drawPolarisStar(g2, x + pad, y + h - pad, r, color);
        drawPolarisStar(g2, x + w - pad, y + h - pad, r, color);
        // Small secondary stars
        Color faint = CelestialTheme.withAlpha(color, Math.max(30, color.getAlpha() / 2));
        drawPolarisStar(g2, x + pad + 14, y + pad - 4, 2.5f, faint);
        drawPolarisStar(g2, x + w - pad - 14, y + h - pad + 4, 2.5f, faint);
    }

    /**
     * Draws faint astrolabe rings and a subtle circuit/wire constellation line in the background.
     * Alpha should be low (~0.08-0.12) to keep text readable.
     */
    public static void drawAstrolabeRings(Graphics2D g2, int x, int y, int w, int h, float alpha) {
        float a = Math.max(0f, Math.min(1f, alpha));
        Color ring = CelestialTheme.withAlpha(CelestialTheme.CHAMPAGNE_GOLD, (int) (90 * a));
        Color ring2 = CelestialTheme.withAlpha(CelestialTheme.STARLIGHT_IVORY, (int) (55 * a));
        Color circuit = CelestialTheme.withAlpha(CelestialTheme.ANTIQUE_BRASS, (int) (70 * a));

        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(1f));

        // Main rings centered roughly in the panel
        float cx = x + w * 0.72f;
        float cy = y + h * 0.45f;
        float base = Math.min(w, h) * 0.28f;
        for (int i = 1; i <= 3; i++) {
            float r = base * (0.45f + i * 0.32f);
            g2.setColor(i == 2 ? ring : ring2);
            g2.draw(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
        }

        // Crosshair / meridians
        g2.setColor(ring2);
        g2.draw(new Line2D.Float(cx - base * 1.6f, cy, cx + base * 1.6f, cy));
        g2.draw(new Line2D.Float(cx, cy - base * 1.6f, cx, cy + base * 1.6f));
        g2.draw(new Arc2D.Float(cx - base * 0.55f, cy - base * 1.35f, base * 1.1f, base * 2.7f, 0, 360, Arc2D.OPEN));

        // Small tick marks
        g2.setColor(ring);
        for (int i = 0; i < 24; i++) {
            double ang = Math.toRadians(i * 15);
            float r1 = base * 1.35f;
            float r2 = base * (i % 6 == 0 ? 1.52f : 1.44f);
            g2.draw(new Line2D.Float((float) (cx + Math.cos(ang) * r1), (float) (cy + Math.sin(ang) * r1),
                    (float) (cx + Math.cos(ang) * r2), (float) (cy + Math.sin(ang) * r2)));
        }

        // Subtle circuit/wire constellation lines across panel
        g2.setColor(circuit);
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        float lx = x + w * 0.06f;
        float ly = y + h * 0.72f;
        g2.draw(new Line2D.Float(lx, ly, lx + w * 0.18f, ly));
        g2.draw(new Line2D.Float(lx + w * 0.18f, ly, lx + w * 0.24f, ly - h * 0.12f));
        g2.draw(new Line2D.Float(lx + w * 0.24f, ly - h * 0.12f, lx + w * 0.40f, ly - h * 0.12f));
        drawPolarisStar(g2, lx, ly, 2.5f, ring);
        drawPolarisStar(g2, lx + w * 0.24f, ly - h * 0.12f, 2.0f, ring);
        drawPolarisStar(g2, lx + w * 0.40f, ly - h * 0.12f, 2.5f, ring);

        // Secondary circuit trace top-left
        float tx = x + w * 0.08f;
        float ty = y + h * 0.18f;
        g2.draw(new Line2D.Float(tx, ty, tx + w * 0.12f, ty));
        g2.draw(new Line2D.Float(tx + w * 0.12f, ty, tx + w * 0.12f, ty + h * 0.10f));
        g2.draw(new Line2D.Float(tx + w * 0.12f, ty + h * 0.10f, tx + w * 0.26f, ty + h * 0.10f));
        drawPolarisStar(g2, tx, ty, 2.0f, ring2);
        drawPolarisStar(g2, tx + w * 0.26f, ty + h * 0.10f, 2.0f, ring2);

        g2.setStroke(old);
    }

    /**
     * Draws a gothic arch header motif with radiating starburst lines.
     * Useful for leaderboard sidebars.
     */
    public static void drawGothicArch(Graphics2D g2, int x, int y, int w, int h, float alpha) {
        float a = Math.max(0f, Math.min(1f, alpha));
        Color line = CelestialTheme.withAlpha(CelestialTheme.CHAMPAGNE_GOLD, (int) (95 * a));
        Color faint = CelestialTheme.withAlpha(CelestialTheme.STARLIGHT_IVORY, (int) (50 * a));

        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(1f));

        float cx = x + w / 2f;
        float archTop = y + h * 0.10f;
        float archBase = y + h * 0.42f;
        float archW = w * 0.70f;

        // Pointed arch (two arcs meeting at top)
        Path2D arch = new Path2D.Float();
        arch.moveTo(cx - archW / 2f, archBase);
        arch.quadTo(cx - archW / 2f, archTop + (archBase - archTop) * 0.25f, cx, archTop);
        arch.quadTo(cx + archW / 2f, archTop + (archBase - archTop) * 0.25f, cx + archW / 2f, archBase);
        g2.setColor(line);
        g2.draw(arch);

        // Inner arch
        float inset = w * 0.08f;
        Path2D inner = new Path2D.Float();
        inner.moveTo(cx - archW / 2f + inset, archBase - inset * 0.2f);
        inner.quadTo(cx - archW / 2f + inset, archTop + inset + (archBase - archTop) * 0.25f, cx, archTop + inset);
        inner.quadTo(cx + archW / 2f - inset, archTop + inset + (archBase - archTop) * 0.25f, cx + archW / 2f - inset, archBase - inset * 0.2f);
        g2.setColor(faint);
        g2.draw(inner);

        // Radiating starburst lines from arch apex
        g2.setColor(faint);
        int rays = 9;
        float rayLen = h * 0.22f;
        for (int i = 0; i < rays; i++) {
            double ang = Math.toRadians(200 + i * (140.0 / (rays - 1))); // fan downward
            float ex = cx + (float) (Math.cos(ang) * rayLen);
            float ey = archTop + 10 + (float) (Math.sin(ang) * rayLen);
            // clamp rays to go mostly downward/sideways
            g2.draw(new Line2D.Float(cx, archTop + 10, ex, ey));
        }

        // Keystone star
        drawPolarisStar(g2, cx, archTop + 6, 5f, line);
        // Base stars
        drawPolarisStar(g2, cx - archW / 2f, archBase, 3.5f, line);
        drawPolarisStar(g2, cx + archW / 2f, archBase, 3.5f, line);

        g2.setStroke(old);
    }

    /**
     * Draws a small compass/globe emblem for dialog footers.
     */
    public static void drawCompassEmblem(Graphics2D g2, float cx, float cy, float radius, Color color) {
        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(color);
        g2.draw(new Ellipse2D.Float(cx - radius, cy - radius, radius * 2, radius * 2));
        g2.draw(new Ellipse2D.Float(cx - radius * 0.55f, cy - radius * 0.55f, radius * 1.1f, radius * 1.1f));
        // Cross lines
        g2.draw(new Line2D.Float(cx - radius, cy, cx + radius, cy));
        g2.draw(new Line2D.Float(cx, cy - radius, cx, cy + radius));
        // Diamond needle
        Path2D needle = new Path2D.Float();
        needle.moveTo(cx, cy - radius * 0.85f);
        needle.lineTo(cx + radius * 0.18f, cy);
        needle.lineTo(cx, cy + radius * 0.85f);
        needle.lineTo(cx - radius * 0.18f, cy);
        needle.closePath();
        g2.setColor(CelestialTheme.withAlpha(color, 120));
        g2.fill(needle);
        g2.setColor(color);
        g2.draw(needle);
        // Small ticks
        for (int i = 0; i < 8; i++) {
            double ang = Math.toRadians(i * 45);
            float r1 = radius * 0.82f;
            float r2 = radius * 0.95f;
            g2.draw(new Line2D.Float((float) (cx + Math.cos(ang) * r1), (float) (cy + Math.sin(ang) * r1),
                    (float) (cx + Math.cos(ang) * r2), (float) (cy + Math.sin(ang) * r2)));
        }
        g2.setStroke(old);
    }

    /**
     * Paints a subtle vertical gradient wash (top lighter, bottom darker) to give depth.
     */
    public static void paintPanelWash(Graphics2D g2, int x, int y, int w, int h) {
        Color top = new Color(35, 45, 85, 60);
        Color bottom = new Color(5, 6, 12, 60);
        java.awt.GradientPaint gp = new java.awt.GradientPaint(x, y, top, x, y + h, bottom);
        java.awt.Paint old = g2.getPaint();
        g2.setPaint(gp);
        g2.fillRect(x, y, w, h);
        g2.setPaint(old);
    }

    /**
     * Builds a notched-rectangle shape (useful for clip/borders if needed).
     */
    public static Shape createNotchedRect(int x, int y, int w, int h, int n) {
        Path2D p = new Path2D.Float();
        p.moveTo(x + n, y);
        p.lineTo(x + w - n, y);
        p.lineTo(x + w - n, y + n);
        p.lineTo(x + w, y + n);
        p.lineTo(x + w, y + h - n);
        p.lineTo(x + w - n, y + h - n);
        p.lineTo(x + w - n, y + h);
        p.lineTo(x + n, y + h);
        p.lineTo(x + n, y + h - n);
        p.lineTo(x, y + h - n);
        p.lineTo(x, y + n);
        p.lineTo(x + n, y + n);
        p.closePath();
        return p;
    }
}
