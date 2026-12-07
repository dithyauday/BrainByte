package quiz.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Shared visual theme for the Brainbyte / QuizNet celestial-steampunk UI.
 * Centralizes palette, fonts, and common rendering helpers.
 */
public final class CelestialTheme {

    // Palette
    public static final Color OBSIDIAN = new Color(0x07, 0x08, 0x0C);
    public static final Color MIDNIGHT_INDIGO = new Color(0x13, 0x1A, 0x3A);
    public static final Color MIDNIGHT_PANEL = new Color(14, 19, 40, 235);
    public static final Color MIDNIGHT_PANEL_SOLID = new Color(14, 19, 40);
    public static final Color CHAMPAGNE_GOLD = new Color(0xD6, 0xC5, 0x9E);
    public static final Color ANTIQUE_BRASS = new Color(0x9A, 0x87, 0x5E);
    public static final Color STARLIGHT_IVORY = new Color(0xF4, 0xEF, 0xE6);
    public static final Color EMERALD = new Color(0x3E, 0x7D, 0x5A);
    public static final Color CRIMSON = new Color(0x8A, 0x2A, 0x3B);

    // Derived / utility tones
    public static final Color GOLD_DIM = new Color(0xD6, 0xC5, 0x9E, 120);
    public static final Color GOLD_SOFT = new Color(0xD6, 0xC5, 0x9E, 60);
    public static final Color IVORY_DIM = new Color(0xF4, 0xEF, 0xE6, 170);
    public static final Color PANEL_HIGHLIGHT = new Color(30, 40, 75, 235);
    public static final Color INPUT_BG = new Color(9, 12, 24);
    public static final Color LOG_BG = new Color(8, 10, 18);
    public static final Color HOVER_GLOW = new Color(0xD6, 0xC5, 0x9E, 45);
    public static final Color SELECTED_GLOW = new Color(0xD6, 0xC5, 0x9E, 70);
    public static final Color CORRECT_FILL = new Color(62, 125, 90, 90);
    public static final Color WRONG_FILL = new Color(138, 42, 59, 90);

    // Fonts
    public static final Font HEADING_FONT = pickFont(
            new String[]{"Palatino Linotype", "Book Antiqua", "Georgia", "Times New Roman", "Serif"},
            Font.BOLD, 24);
    public static final Font TITLE_FONT = pickFont(
            new String[]{"Palatino Linotype", "Book Antiqua", "Georgia", "Times New Roman", "Serif"},
            Font.BOLD, 20);
    public static final Font SUBHEADING_FONT = pickFont(
            new String[]{"Palatino Linotype", "Book Antiqua", "Georgia", "Times New Roman", "Serif"},
            Font.PLAIN, 15);
    public static final Font BODY_FONT = pickFont(
            new String[]{"Segoe UI", "Arial", "Helvetica", "SansSerif"},
            Font.PLAIN, 14);
    public static final Font BODY_BOLD = pickFont(
            new String[]{"Segoe UI", "Arial", "Helvetica", "SansSerif"},
            Font.BOLD, 14);
    public static final Font BUTTON_FONT = pickFont(
            new String[]{"Segoe UI", "Arial", "Helvetica", "SansSerif"},
            Font.BOLD, 14);
    public static final Font LABEL_FONT = pickFont(
            new String[]{"Segoe UI", "Arial", "Helvetica", "SansSerif"},
            Font.PLAIN, 13);
    public static final Font MONO_FONT = pickFont(
            new String[]{"Consolas", "Monospaced", "Courier New"},
            Font.PLAIN, 13);
    public static final Font MONO_BOLD = pickFont(
            new String[]{"Consolas", "Monospaced", "Courier New"},
            Font.BOLD, 14);
    public static final Font SMALL_MONO = pickFont(
            new String[]{"Consolas", "Monospaced", "Courier New"},
            Font.PLAIN, 12);

    private CelestialTheme() {
        // Utility class
    }

    /**
     * Picks the first available font family from the list.
     */
    public static Font pickFont(String[] families, int style, int size) {
        String[] available = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        java.util.Set<String> availableSet = new java.util.HashSet<String>();
        for (String name : available) {
            availableSet.add(name.toLowerCase());
        }
        for (String family : families) {
            if ("Serif".equalsIgnoreCase(family) || "SansSerif".equalsIgnoreCase(family)
                    || "Monospaced".equalsIgnoreCase(family) || "Dialog".equalsIgnoreCase(family)) {
                return new Font(family, style, size);
            }
            if (availableSet.contains(family.toLowerCase())) {
                return new Font(family, style, size);
            }
        }
        return new Font("SansSerif", style, size);
    }

    /**
     * Applies high-quality rendering hints for vector/icon painting.
     */
    public static void applyQualityHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /**
     * Returns a color with a modified alpha, clamped to [0, 255].
     */
    public static Color withAlpha(Color color, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), a);
    }
}
