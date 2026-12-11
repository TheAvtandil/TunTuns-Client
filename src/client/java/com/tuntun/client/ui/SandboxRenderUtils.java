package com.tuntun.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * Shared custom black-and-grey sandbox UI rendering helpers built on GuiGraphicsExtractor.
 * [VERIFY 26.3] Confirm GuiGraphicsExtractor#fill, fillGradient, outline, and text
 * signatures against ./gradlew genSources.
 */
public final class SandboxRenderUtils {
    private SandboxRenderUtils() {
    }

    /**
     * Renders the full-screen obsidian/charcoal gradient backdrop with a subtle 24px technical grid.
     */
    public static void drawSandboxBackdrop(GuiGraphicsExtractor graphics, int width, int height) {
        graphics.fillGradient(0, 0, width, height, SandboxTheme.BG_TOP, SandboxTheme.BG_BOTTOM);

        // Subtle technical sandbox grid
        for (int x = 0; x < width; x += SandboxTheme.GRID_SPACING) {
            graphics.fill(x, 0, x + 1, height, SandboxTheme.BG_GRID_LINE);
        }
        for (int y = 0; y < height; y += SandboxTheme.GRID_SPACING) {
            graphics.fill(0, y, width, y + 1, SandboxTheme.BG_GRID_LINE);
        }

        // Subtle horizontal accent rules along top & bottom edges
        drawHorizontalGradient(graphics, 0, 0, width, 2, SandboxTheme.BORDER_MUTED, SandboxTheme.BORDER_DEFAULT);
        drawHorizontalGradient(graphics, 0, height - 2, width, 2, SandboxTheme.BORDER_DEFAULT, SandboxTheme.BORDER_MUTED);
    }

    /**
     * Draws a clean horizontal ARGB gradient using stepped vertical strips.
     */
    public static void drawHorizontalGradient(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            int leftColor,
            int rightColor
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int steps = Math.max(1, Math.min(width, 32));
        for (int i = 0; i < steps; i++) {
            float t = steps == 1 ? 0.0f : (float) i / (steps - 1);
            int x0 = x + (i * width) / steps;
            int x1 = x + ((i + 1) * width) / steps;
            if (x1 > x0) {
                graphics.fill(x0, y, x1, y + height, lerpArgb(leftColor, rightColor, t));
            }
        }
    }

    /**
     * Draws a black-and-grey sandbox panel with vertical gradient, crisp 1px border,
     * and subtle corner ticks.
     */
    public static void drawPanel(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            boolean accented
    ) {
        graphics.fillGradient(x, y, x + width, y + height, SandboxTheme.PANEL_TOP, SandboxTheme.PANEL_BOTTOM);
        // Subtle 1px top highlight bar
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, SandboxTheme.INNER_SHEEN);

        int borderColor = accented ? SandboxTheme.BORDER_HOVER : SandboxTheme.BORDER_DEFAULT;
        graphics.outline(x, y, width, height, borderColor);

        drawCornerTicks(graphics, x, y, width, height, accented ? SandboxTheme.BORDER_ACCENT : SandboxTheme.CORNER_TICK);
    }

    /**
     * Draws a horizontal gradient header bar inside a panel.
     */
    public static void drawHeaderBar(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height
    ) {
        drawHorizontalGradient(graphics, x, y, width, height, SandboxTheme.HEADER_LEFT, SandboxTheme.HEADER_RIGHT);
        graphics.fill(x, y + height - 1, x + width, y + height, SandboxTheme.BORDER_DEFAULT);
    }

    /**
     * Draws the custom black-and-grey sandbox button surface used by SandboxButton
     * and the restyled Multiplayer screen buttons.
     */
    public static void drawButtonSurface(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            boolean hovered,
            boolean active,
            boolean highlighted
    ) {
        if (!active) {
            graphics.fill(x, y, x + width, y + height, SandboxTheme.BTN_DISABLED);
            graphics.outline(x, y, width, height, SandboxTheme.BORDER_MUTED);
            return;
        }

        int top = highlighted ? SandboxTheme.BTN_ACTIVE_TOP
                : (hovered ? SandboxTheme.BTN_HOVER_TOP : SandboxTheme.BTN_TOP);
        int bottom = highlighted ? SandboxTheme.BTN_ACTIVE_BOTTOM
                : (hovered ? SandboxTheme.BTN_HOVER_BOTTOM : SandboxTheme.BTN_BOTTOM);

        graphics.fillGradient(x, y, x + width, y + height, top, bottom);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, SandboxTheme.INNER_SHEEN);

        int border = hovered ? SandboxTheme.BORDER_HOVER
                : (highlighted ? SandboxTheme.BORDER_ACCENT : SandboxTheme.BORDER_DEFAULT);
        graphics.outline(x, y, width, height, border);

        if (hovered || highlighted) {
            // Left 2px vertical accent bar on active/hovered sandbox buttons
            graphics.fill(x + 1, y + 2, x + 3, y + height - 2,
                    highlighted ? SandboxTheme.BORDER_ACCENT : SandboxTheme.BORDER_HOVER);
        }
    }

    public static void drawCornerTicks(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            int color
    ) {
        int s = Math.min(SandboxTheme.CORNER_TICK_SIZE, Math.min(width, height) / 2);
        // Top-left
        graphics.fill(x, y, x + s, y + 1, color);
        graphics.fill(x, y, x + 1, y + s, color);
        // Top-right
        graphics.fill(x + width - s, y, x + width, y + 1, color);
        graphics.fill(x + width - 1, y, x + width, y + s, color);
        // Bottom-left
        graphics.fill(x, y + height - 1, x + s, y + height, color);
        graphics.fill(x, y + height - s, x + 1, y + height, color);
        // Bottom-right
        graphics.fill(x + width - s, y + height - 1, x + width, y + height, color);
        graphics.fill(x + width - 1, y + height - s, x + width, y + height, color);
    }

    public static void drawText(
            GuiGraphicsExtractor graphics,
            Font font,
            Component text,
            int x,
            int y,
            int color,
            boolean shadow
    ) {
        // [VERIFY 26.3] GuiGraphicsExtractor#text(Font, Component, int, int, int, boolean)
        graphics.text(font, text, x, y, color, shadow);
    }

    public static void drawText(
            GuiGraphicsExtractor graphics,
            Font font,
            String text,
            int x,
            int y,
            int color,
            boolean shadow
    ) {
        graphics.text(font, Component.literal(text), x, y, color, shadow);
    }

    /**
     * Draws text clipped with "..." so it never overflows into adjacent buttons or panel borders.
     */
    public static void drawTrimmedText(
            GuiGraphicsExtractor graphics,
            Font font,
            String text,
            int x,
            int y,
            int maxWidth,
            int color,
            boolean shadow
    ) {
        drawText(graphics, font, trimToWidth(font, text, maxWidth), x, y, color, shadow);
    }

    public static String trimToWidth(Font font, String text, int maxWidth) {
        if (text == null || text.isEmpty() || maxWidth <= 0) {
            return "";
        }
        if (font.width(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int ellipsisWidth = font.width(ellipsis);
        if (maxWidth <= ellipsisWidth) {
            return "";
        }
        int end = text.length();
        while (end > 0 && font.width(text.substring(0, end)) + ellipsisWidth > maxWidth) {
            end--;
        }
        return text.substring(0, end) + ellipsis;
    }

    public static void drawCenteredText(
            GuiGraphicsExtractor graphics,
            Font font,
            Component text,
            int centerX,
            int y,
            int color,
            boolean shadow
    ) {
        int textWidth = font.width(text);
        graphics.text(font, text, centerX - (textWidth / 2), y, color, shadow);
    }

    private static int lerpArgb(int c1, int c2, float t) {
        int a1 = (c1 >>> 24) & 0xFF;
        int r1 = (c1 >>> 16) & 0xFF;
        int g1 = (c1 >>> 8) & 0xFF;
        int b1 = c1 & 0xFF;

        int a2 = (c2 >>> 24) & 0xFF;
        int r2 = (c2 >>> 16) & 0xFF;
        int g2 = (c2 >>> 8) & 0xFF;
        int b2 = c2 & 0xFF;

        int a = Math.round(a1 + (a2 - a1) * t);
        int r = Math.round(r1 + (r2 - r1) * t);
        int g = Math.round(g1 + (g2 - g1) * t);
        int b = Math.round(b1 + (b2 - b1) * t);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
