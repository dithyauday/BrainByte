package quiz.ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom anti-aliased vector icon painter for network/telemetry motifs.
 * Icons are rendered in the Celestial theme palette and can be used directly as Swing Icons.
 */
public final class NetworkIconPainter implements Icon {

    public enum IconType {
        TCP_SOCKET,
        ETHERNET_WIRE,
        WIFI_SIGNAL,
        INTERNET_GLOBE,
        SERVER_NODE
    }

    public enum Status {
        NORMAL,
        CONNECTED,
        DISCONNECTED,
        ACTIVE
    }

    private final IconType type;
    private final int size;
    private Status status;
    private float phase; // 0..1, used for pulse/animation

    public NetworkIconPainter(IconType type, int size) {
        this(type, size, Status.NORMAL);
    }

    public NetworkIconPainter(IconType type, int size, Status status) {
        this.type = type;
        this.size = Math.max(16, size);
        this.status = status == null ? Status.NORMAL : status;
        this.phase = 0f;
    }

    public IconType getType() {
        return type;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status == null ? Status.NORMAL : status;
    }

    public float getPhase() {
        return phase;
    }

    public void setPhase(float phase) {
        float p = phase % 1f;
        if (p < 0f) p += 1f;
        this.phase = p;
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
            CelestialTheme.applyQualityHints(g2);
            g2.translate(x, y);
            switch (type) {
                case TCP_SOCKET:
                    drawTcpSocket(g2);
                    break;
                case ETHERNET_WIRE:
                    drawEthernetWire(g2);
                    break;
                case WIFI_SIGNAL:
                    drawWifiSignal(g2);
                    break;
                case INTERNET_GLOBE:
                    drawInternetGlobe(g2);
                    break;
                case SERVER_NODE:
                    drawServerNode(g2);
                    break;
                default:
                    drawInternetGlobe(g2);
                    break;
            }
        } finally {
            g2.dispose();
        }
    }

    /* ---------------- TCP SOCKET ---------------- */

    private void drawTcpSocket(Graphics2D g2) {
        float s = size;
        float pad = s * 0.12f;
        float midY = s * 0.52f;
        float plugW = s * 0.28f;
        float plugH = s * 0.30f;
        float gap = (status == Status.DISCONNECTED) ? s * 0.18f : s * 0.06f;

        Color metal = CelestialTheme.CHAMPAGNE_GOLD;
        Color metalDark = CelestialTheme.ANTIQUE_BRASS;
        Color accent = status == Status.DISCONNECTED ? CelestialTheme.CRIMSON
                : (status == Status.CONNECTED || status == Status.ACTIVE ? CelestialTheme.EMERALD : CelestialTheme.STARLIGHT_IVORY);

        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(Math.max(1.2f, s * 0.055f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Left plug body
        RoundRectangle2D left = new RoundRectangle2D.Float(pad, midY - plugH / 2f, plugW, plugH, s * 0.06f, s * 0.06f);
        g2.setColor(new Color(18, 24, 45));
        g2.fill(left);
        g2.setColor(metal);
        g2.draw(left);

        // Left prongs
        float prongLen = s * 0.12f;
        float prongY1 = midY - plugH * 0.20f;
        float prongY2 = midY + plugH * 0.20f;
        g2.setColor(metalDark);
        g2.draw(new Line2D.Float(pad + plugW, prongY1, pad + plugW + prongLen, prongY1));
        g2.draw(new Line2D.Float(pad + plugW, prongY2, pad + plugW + prongLen, prongY2));

        // Right socket body
        float rightX = pad + plugW + prongLen + gap;
        RoundRectangle2D right = new RoundRectangle2D.Float(rightX, midY - plugH / 2f, plugW, plugH, s * 0.06f, s * 0.06f);
        g2.setColor(new Color(18, 24, 45));
        g2.fill(right);
        g2.setColor(metal);
        g2.draw(right);

        // Socket holes
        g2.setColor(metalDark);
        float holeX = rightX + s * 0.05f;
        g2.draw(new Line2D.Float(holeX, prongY1, holeX + s * 0.06f, prongY1));
        g2.draw(new Line2D.Float(holeX, prongY2, holeX + s * 0.06f, prongY2));

        // Cable tails
        g2.setColor(metalDark);
        g2.draw(new Line2D.Float(pad * 0.3f, midY, pad, midY));
        g2.draw(new Line2D.Float(rightX + plugW, midY, s - pad * 0.3f, midY));

        // Link spark / status indicator
        float sparkCx = pad + plugW + prongLen + gap / 2f;
        float sparkCy = midY;
        if (status != Status.DISCONNECTED) {
            g2.setColor(CelestialTheme.withAlpha(accent, 60));
            g2.fill(new Ellipse2D.Float(sparkCx - s * 0.10f, sparkCy - s * 0.10f, s * 0.20f, s * 0.20f));
            g2.setColor(accent);
            drawSpark(g2, sparkCx, sparkCy, s * 0.10f);
        } else {
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(Math.max(1.2f, s * 0.06f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Line2D.Float(sparkCx - s * 0.06f, sparkCy - s * 0.06f, sparkCx + s * 0.06f, sparkCy + s * 0.06f));
            g2.draw(new Line2D.Float(sparkCx + s * 0.06f, sparkCy - s * 0.06f, sparkCx - s * 0.06f, sparkCy + s * 0.06f));
        }

        g2.setStroke(old);
    }

    private void drawSpark(Graphics2D g2, float cx, float cy, float r) {
        Path2D p = new Path2D.Float();
        p.moveTo(cx, cy - r);
        p.lineTo(cx + r * 0.25f, cy - r * 0.15f);
        p.lineTo(cx + r, cy);
        p.lineTo(cx + r * 0.25f, cy + r * 0.15f);
        p.lineTo(cx, cy + r);
        p.lineTo(cx - r * 0.25f, cy + r * 0.15f);
        p.lineTo(cx - r, cy);
        p.lineTo(cx - r * 0.25f, cy - r * 0.15f);
        p.closePath();
        g2.fill(p);
    }

    /* ---------------- ETHERNET / PACKET BUS ---------------- */

    private void drawEthernetWire(Graphics2D g2) {
        float s = size;
        float pad = s * 0.10f;
        float y = s * 0.56f;
        float nodeR = s * 0.11f;
        float leftX = pad + nodeR;
        float rightX = s - pad - nodeR;

        Color wire = CelestialTheme.ANTIQUE_BRASS;
        Color pulse = status == Status.DISCONNECTED ? CelestialTheme.CRIMSON : CelestialTheme.CHAMPAGNE_GOLD;
        Color node = status == Status.DISCONNECTED ? CelestialTheme.CRIMSON
                : (status == Status.ACTIVE || status == Status.CONNECTED ? CelestialTheme.EMERALD : CelestialTheme.CHAMPAGNE_GOLD);

        Stroke old = g2.getStroke();
        // Wire
        g2.setStroke(new BasicStroke(Math.max(1.2f, s * 0.06f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(wire);
        g2.draw(new Line2D.Float(leftX + nodeR, y, rightX - nodeR, y));

        // Little circuit branches
        g2.setStroke(new BasicStroke(Math.max(1f, s * 0.035f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        float mid = (leftX + rightX) / 2f;
        g2.draw(new Line2D.Float(mid, y, mid, y - s * 0.18f));
        g2.draw(new Line2D.Float(mid, y - s * 0.18f, mid + s * 0.16f, y - s * 0.18f));
        g2.draw(new Line2D.Float(mid - s * 0.18f, y, mid - s * 0.18f, y + s * 0.14f));

        // Nodes
        g2.setColor(new Color(18, 24, 45));
        g2.fill(new Ellipse2D.Float(leftX - nodeR, y - nodeR, nodeR * 2, nodeR * 2));
        g2.fill(new Ellipse2D.Float(rightX - nodeR, y - nodeR, nodeR * 2, nodeR * 2));
        g2.setColor(node);
        g2.draw(new Ellipse2D.Float(leftX - nodeR, y - nodeR, nodeR * 2, nodeR * 2));
        g2.draw(new Ellipse2D.Float(rightX - nodeR, y - nodeR, nodeR * 2, nodeR * 2));
        g2.fill(new Ellipse2D.Float(leftX - nodeR * 0.35f, y - nodeR * 0.35f, nodeR * 0.7f, nodeR * 0.7f));
        g2.fill(new Ellipse2D.Float(rightX - nodeR * 0.35f, y - nodeR * 0.35f, nodeR * 0.7f, nodeR * 0.7f));

        // Data pulse dots (animated by phase)
        if (status != Status.DISCONNECTED) {
            int pulses = 3;
            for (int i = 0; i < pulses; i++) {
                float t = (phase + (i / (float) pulses)) % 1f;
                float px = leftX + nodeR + t * ((rightX - nodeR) - (leftX + nodeR));
                float pr = s * 0.045f;
                g2.setColor(CelestialTheme.withAlpha(pulse, 70));
                g2.fill(new Ellipse2D.Float(px - pr * 1.8f, y - pr * 1.8f, pr * 3.6f, pr * 3.6f));
                g2.setColor(pulse);
                g2.fill(new Ellipse2D.Float(px - pr, y - pr, pr * 2, pr * 2));
            }
        } else {
            // broken link mark
            g2.setColor(CelestialTheme.CRIMSON);
            g2.draw(new Line2D.Float(mid - s * 0.06f, y - s * 0.08f, mid + s * 0.06f, y + s * 0.08f));
            g2.draw(new Line2D.Float(mid + s * 0.06f, y - s * 0.08f, mid - s * 0.06f, y + s * 0.08f));
        }
        g2.setStroke(old);
    }

    /* ---------------- WIFI / SIGNAL ---------------- */

    private void drawWifiSignal(Graphics2D g2) {
        float s = size;
        float cx = s * 0.50f;
        float cy = s * 0.76f;

        Color active = status == Status.DISCONNECTED ? CelestialTheme.CRIMSON
                : (status == Status.CONNECTED || status == Status.ACTIVE ? CelestialTheme.EMERALD : CelestialTheme.CHAMPAGNE_GOLD);
        Color dim = CelestialTheme.withAlpha(CelestialTheme.ANTIQUE_BRASS, 120);

        // Polaris/star node at bottom
        drawPolarisStar(g2, cx, cy, s * 0.10f, active, true);

        // Radiating arcs
        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(Math.max(1.2f, s * 0.06f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int bars = 3;
        for (int i = 1; i <= bars; i++) {
            float r = s * (0.16f + i * 0.17f);
            boolean lit;
            if (status == Status.DISCONNECTED) {
                lit = (i == 1); // only innermost faintly lit to hint "off"
            } else if (status == Status.ACTIVE) {
                // animate highlight outward
                float threshold = phase * (bars + 0.5f);
                lit = i <= Math.ceil(threshold);
            } else {
                lit = true;
            }
            g2.setColor(lit ? active : dim);
            Arc2D arc = new Arc2D.Float(cx - r, cy - r, r * 2, r * 2, 200, 140, Arc2D.OPEN);
            g2.draw(arc);
        }
        g2.setStroke(old);
    }

    /* ---------------- INTERNET GLOBE / ASTROLABE ---------------- */

    private void drawInternetGlobe(Graphics2D g2) {
        float s = size;
        float cx = s * 0.5f;
        float cy = s * 0.52f;
        float r = s * 0.30f;

        Color ring = CelestialTheme.CHAMPAGNE_GOLD;
        Color grid = CelestialTheme.withAlpha(CelestialTheme.STARLIGHT_IVORY, 170);
        Color axis = CelestialTheme.ANTIQUE_BRASS;
        Color glow = status == Status.CONNECTED || status == Status.ACTIVE ? CelestialTheme.EMERALD : CelestialTheme.CHAMPAGNE_GOLD;

        Stroke old = g2.getStroke();

        // Outer astrolabe ring
        g2.setStroke(new BasicStroke(Math.max(1.1f, s * 0.05f)));
        g2.setColor(ring);
        g2.draw(new Ellipse2D.Float(cx - r * 1.25f, cy - r * 1.05f, r * 2.5f, r * 2.1f));
        // small ticks on ring
        g2.setStroke(new BasicStroke(Math.max(1f, s * 0.03f)));
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(i * 30);
            float x1 = (float) (cx + Math.cos(a) * r * 1.25f);
            float y1 = (float) (cy + Math.sin(a) * r * 1.05f);
            float x2 = (float) (cx + Math.cos(a) * r * 1.40f);
            float y2 = (float) (cy + Math.sin(a) * r * 1.18f);
            g2.draw(new Line2D.Float(x1, y1, x2, y2));
        }

        // Globe
        g2.setStroke(new BasicStroke(Math.max(1.1f, s * 0.05f)));
        g2.setColor(new Color(18, 24, 45));
        g2.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
        g2.setColor(grid);
        g2.draw(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));

        // Latitude lines
        g2.setStroke(new BasicStroke(Math.max(0.8f, s * 0.025f)));
        g2.setColor(CelestialTheme.withAlpha(CelestialTheme.STARLIGHT_IVORY, 120));
        g2.draw(new Arc2D.Float(cx - r, cy - r * 0.35f, r * 2, r * 0.7f, 0, 180, Arc2D.OPEN));
        g2.draw(new Arc2D.Float(cx - r, cy - r * 0.35f, r * 2, r * 0.7f, 180, 180, Arc2D.OPEN));
        g2.draw(new Line2D.Float(cx - r, cy, cx + r, cy));

        // Longitude meridians
        g2.draw(new Ellipse2D.Float(cx - r * 0.45f, cy - r, r * 0.9f, r * 2));
        g2.draw(new Line2D.Float(cx, cy - r, cx, cy + r));

        // Axis tilt line
        g2.setColor(axis);
        g2.setStroke(new BasicStroke(Math.max(0.8f, s * 0.03f)));
        g2.draw(new Line2D.Float(cx - r * 0.25f, cy - r * 1.15f, cx + r * 0.25f, cy + r * 1.15f));

        // Status glow node
        float nx = cx + r * 0.45f;
        float ny = cy - r * 0.25f;
        g2.setColor(CelestialTheme.withAlpha(glow, 70));
        g2.fill(new Ellipse2D.Float(nx - s * 0.07f, ny - s * 0.07f, s * 0.14f, s * 0.14f));
        g2.setColor(glow);
        g2.fill(new Ellipse2D.Float(nx - s * 0.03f, ny - s * 0.03f, s * 0.06f, s * 0.06f));

        // Small sparkle
        drawPolarisStar(g2, cx - r * 0.85f, cy - r * 0.85f, s * 0.06f, CelestialTheme.CHAMPAGNE_GOLD, false);

        g2.setStroke(old);
    }

    /* ---------------- SERVER RACK / HOST NODE ---------------- */

    private void drawServerNode(Graphics2D g2) {
        float s = size;
        float pad = s * 0.18f;
        float x = pad;
        float y = s * 0.10f;
        float w = s - pad * 2;
        float h = s * 0.78f;

        Color frame = CelestialTheme.CHAMPAGNE_GOLD;
        Color frameDark = CelestialTheme.ANTIQUE_BRASS;
        Color led = status == Status.DISCONNECTED ? CelestialTheme.CRIMSON
                : (status == Status.ACTIVE ? pulseColor(CelestialTheme.EMERALD) : CelestialTheme.EMERALD);
        Color led2 = status == Status.DISCONNECTED ? CelestialTheme.CRIMSON
                : (status == Status.ACTIVE ? pulseColor(CelestialTheme.CHAMPAGNE_GOLD) : CelestialTheme.CHAMPAGNE_GOLD);

        Stroke old = g2.getStroke();
        g2.setStroke(new BasicStroke(Math.max(1.1f, s * 0.05f)));

        // Tower body
        RoundRectangle2D body = new RoundRectangle2D.Float(x, y, w, h, s * 0.08f, s * 0.08f);
        g2.setColor(new Color(18, 24, 45));
        g2.fill(body);
        g2.setColor(frame);
        g2.draw(body);

        // Bays
        g2.setStroke(new BasicStroke(Math.max(0.9f, s * 0.03f)));
        g2.setColor(frameDark);
        int bays = 3;
        float bayH = h * 0.18f;
        float bayX = x + w * 0.14f;
        float bayW = w * 0.52f;
        for (int i = 0; i < bays; i++) {
            float by = y + h * 0.18f + i * (bayH + h * 0.08f);
            g2.draw(new RoundRectangle2D.Float(bayX, by, bayW, bayH, s * 0.02f, s * 0.02f));
        }

        // LEDs
        float ledX = x + w * 0.76f;
        for (int i = 0; i < bays; i++) {
            float ly = y + h * 0.22f + i * (bayH + h * 0.08f);
            Color c = (i == 0) ? led : (i == 1 ? led2 : led);
            g2.setColor(CelestialTheme.withAlpha(c, 70));
            g2.fill(new Ellipse2D.Float(ledX - s * 0.035f, ly - s * 0.01f, s * 0.09f, s * 0.09f));
            g2.setColor(c);
            g2.fill(new Ellipse2D.Float(ledX - s * 0.02f, ly + s * 0.005f, s * 0.05f, s * 0.05f));
        }

        // Base feet
        g2.setColor(frameDark);
        g2.setStroke(new BasicStroke(Math.max(1f, s * 0.04f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Float(x + w * 0.2f, y + h, x + w * 0.2f, y + h + s * 0.05f));
        g2.draw(new Line2D.Float(x + w * 0.8f, y + h, x + w * 0.8f, y + h + s * 0.05f));

        g2.setStroke(old);
    }

    private Color pulseColor(Color base) {
        // phase-based gentle pulse between dim and bright
        float t = (float) (0.6 + 0.4 * Math.sin(phase * Math.PI * 2));
        int a = Math.max(80, Math.min(255, (int) (base.getAlpha() * t + 120 * t)));
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), Math.min(255, a));
    }

    /* ---------------- shared helpers ---------------- */

    private void drawPolarisStar(Graphics2D g2, float cx, float cy, float r, Color color, boolean filled) {
        Path2D star = new Path2D.Float();
        float inner = r * 0.35f;
        // 4-point star
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(-90 + i * 45);
            float rr = (i % 2 == 0) ? r : inner;
            float px = cx + (float) (Math.cos(angle) * rr);
            float py = cy + (float) (Math.sin(angle) * rr);
            if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
        }
        star.closePath();
        g2.setColor(CelestialTheme.withAlpha(color, 70));
        g2.fill(new Ellipse2D.Float(cx - r * 0.7f, cy - r * 0.7f, r * 1.4f, r * 1.4f));
        g2.setColor(color);
        if (filled) {
            g2.fill(star);
        } else {
            Stroke old = g2.getStroke();
            g2.setStroke(new BasicStroke(Math.max(0.8f, r * 0.2f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(star);
            g2.setStroke(old);
        }
    }

    /**
     * Convenience: paints an icon at a given center point/size directly (without creating an Icon instance).
     */
    public static void paint(Graphics2D g2, IconType type, Status status, float phase,
                             int x, int y, int size) {
        NetworkIconPainter p = new NetworkIconPainter(type, size, status);
        p.setPhase(phase);
        p.paintIcon(null, g2, x, y);
    }
}
