package cn.noryea.vortexmod.gui;

import net.minecraft.client.gui.DrawContext;

/** VORTEX-Farben und Zeichenhilfen für alle Screens. Alle Farben sind ARGB. */
final class Ui {
    static final int PANEL_BG = 0xF00F1013;
    static final int SIDE_BG = 0xF0131417;
    static final int BORDER = 0xFF262830;
    static final int ACCENT = 0xFF4F8CFF;
    static final int CARD_BG = 0xFF1A1C21;
    static final int CARD_HOVER = 0xFF22252C;
    static final int CHIP_BG = 0xFF1E2A44;
    static final int TOGGLE_OFF = 0xFF3A3D46;
    static final int TEXT = 0xFFE6E6E6;
    static final int MUTED = 0xFF7F838E;
    static final int PREVIEW_BG = 0xFF0C0D10;
    static final int GROUND = 0xFF1E2026;
    static final int GROUND_LINE = 0xFF2F323B;
    static final int ROW_BG = 0x20FFFFFF;

    private Ui() {
    }

    static void panel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x - 1, y - 1, x + w + 1, y + h + 1, BORDER);
        ctx.fill(x, y, x + w, y + h, PANEL_BG);
    }

    static void toggle(DrawContext ctx, int x, int y, boolean on) {
        ctx.fill(x, y, x + 26, y + 14, on ? ACCENT : TOGGLE_OFF);
        int knob = on ? x + 14 : x + 2;
        ctx.fill(knob, y + 2, knob + 10, y + 12, 0xFFFFFFFF);
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    static String percent(float scale) {
        return Math.round(scale * 100.0F) + "%";
    }
}
