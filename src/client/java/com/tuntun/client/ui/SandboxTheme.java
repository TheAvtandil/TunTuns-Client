package com.tuntun.client.ui;

/**
 * Original black-and-grey "sandbox" color palette and layout metrics.
 * Colors are ARGB (0xAARRGGBB).
 */
public final class SandboxTheme {
    private SandboxTheme() {
    }

    // Backdrop & Grid
    public static final int BG_TOP = 0xFF08090B;
    public static final int BG_BOTTOM = 0xFF111317;
    public static final int BG_GRID_LINE = 0xFF14171C;
    public static final int BG_SCANLINE = 0x10FFFFFF;

    // Panels & Surfaces
    public static final int PANEL_TOP = 0xFF14171C;
    public static final int PANEL_BOTTOM = 0xFF0E1014;
    public static final int HEADER_LEFT = 0xFF1B1F26;
    public static final int HEADER_RIGHT = 0xFF12151A;
    public static final int CARD_BG_TOP = 0xFF171A20;
    public static final int CARD_BG_BOTTOM = 0xFF12151A;

    // Buttons
    public static final int BTN_TOP = 0xFF1A1E24;
    public static final int BTN_BOTTOM = 0xFF12151A;
    public static final int BTN_HOVER_TOP = 0xFF262C35;
    public static final int BTN_HOVER_BOTTOM = 0xFF1C2027;
    public static final int BTN_ACTIVE_TOP = 0xFF2E3540;
    public static final int BTN_ACTIVE_BOTTOM = 0xFF222730;
    public static final int BTN_DISABLED = 0xFF101216;

    // Borders & Accents
    public static final int BORDER_MUTED = 0xFF21252C;
    public static final int BORDER_DEFAULT = 0xFF323842;
    public static final int BORDER_HOVER = 0xFF838C99;
    public static final int BORDER_ACCENT = 0xFFB8C0CC;
    public static final int INNER_SHEEN = 0x1AFFFFFF;
    public static final int CORNER_TICK = 0xFF7B8390;

    // Typography
    public static final int TEXT_PRIMARY = 0xFFE8ECF2;
    public static final int TEXT_SECONDARY = 0xFF9EA6B2;
    public static final int TEXT_MUTED = 0xFF666E7A;
    public static final int TEXT_ENABLED = 0xFFE2E8F0;
    public static final int TEXT_DISABLED = 0xFF6C7480;

    // Layout Metrics
    public static final int GRID_SPACING = 24;
    public static final int CORNER_TICK_SIZE = 4;
}
