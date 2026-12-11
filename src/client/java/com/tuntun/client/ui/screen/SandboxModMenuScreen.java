package com.tuntun.client.ui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.tuntun.client.TunTunClientMod;
import com.tuntun.client.module.ModuleManager;
import com.tuntun.client.module.SandboxModule;
import com.tuntun.client.ui.SandboxRenderUtils;
import com.tuntun.client.ui.SandboxTheme;
import com.tuntun.client.ui.widget.SandboxButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Lightweight Right-Shift Mod Menu for TunTun's Client.
 * Contains a single "sandbox" section populated dynamically from ModuleManager.
 */
public class SandboxModMenuScreen extends Screen {
    private static final int HEADER_HEIGHT = 34;
    private static final int CATEGORY_BAR_HEIGHT = 24;
    private static final int ROW_HEIGHT = 36;
    private static final int ROW_GAP = 6;
    private static final int FOOTER_HEIGHT = 34;
    private static final int TOGGLE_WIDTH = 82;
    private static final int TOGGLE_HEIGHT = 20;
    private static final int CLOSE_WIDTH = 90;

    private final Screen parent;
    private List<SandboxModule> sandboxModules;

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    public SandboxModMenuScreen(Screen parent) {
        super(Component.literal(TunTunClientMod.CLIENT_NAME + " - Sandbox"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        this.sandboxModules = ModuleManager.getInstance().getModulesByCategory(SandboxModule.CATEGORY_SANDBOX);

        this.panelWidth = Math.min(440, this.width - 32);
        int contentHeight = Math.max(1, sandboxModules.size()) * (ROW_HEIGHT + ROW_GAP) + 10;
        this.panelHeight = HEADER_HEIGHT + CATEGORY_BAR_HEIGHT + contentHeight + FOOTER_HEIGHT;
        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = (this.height - this.panelHeight) / 2;

        int listStartY = this.panelY + HEADER_HEIGHT + CATEGORY_BAR_HEIGHT + 8;

        for (int i = 0; i < sandboxModules.size(); i++) {
            SandboxModule module = sandboxModules.get(i);
            if (module.isAlwaysOn()) {
                // Always-on modules keep their active behavior without needing a toggle button.
                continue;
            }
            int rowY = listStartY + i * (ROW_HEIGHT + ROW_GAP);
            int btnX = this.panelX + this.panelWidth - TOGGLE_WIDTH - 18;
            int btnY = rowY + (ROW_HEIGHT - TOGGLE_HEIGHT) / 2;

            addRenderableWidget(new SandboxButton(
                    btnX,
                    btnY,
                    TOGGLE_WIDTH,
                    TOGGLE_HEIGHT,
                    Component.literal(module.isEnabled() ? "ENABLED" : "DISABLED"),
                    null,
                    module.isEnabled(),
                    button -> {
                        module.toggle();
                        button.setMessage(Component.literal(module.isEnabled() ? "ENABLED" : "DISABLED"));
                        button.setHighlighted(module.isEnabled());
                    }
            ));
        }

        // Footer Close button
        addRenderableWidget(new SandboxButton(
                this.panelX + this.panelWidth - CLOSE_WIDTH - 12,
                this.panelY + this.panelHeight - 27,
                CLOSE_WIDTH,
                20,
                Component.literal("Close"),
                btn -> this.onClose()
        ));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (this.minecraft.level == null) {
            // In menu context: full black-and-grey sandbox backdrop
            SandboxRenderUtils.drawSandboxBackdrop(graphics, this.width, this.height);
        } else {
            // In-game context: subtle dark translucent scrim keeping world visible behind the menu
            graphics.fillGradient(0, 0, this.width, this.height, 0xA807080A, 0xC80C0E12);
        }

        // Main menu panel
        SandboxRenderUtils.drawPanel(graphics, panelX, panelY, panelWidth, panelHeight, true);
        SandboxRenderUtils.drawHeaderBar(graphics, panelX + 1, panelY + 1, panelWidth - 2, HEADER_HEIGHT - 1);

        // Single "sandbox" category sub-bar
        int catY = panelY + HEADER_HEIGHT;
        graphics.fill(panelX + 1, catY, panelX + panelWidth - 1, catY + CATEGORY_BAR_HEIGHT, 0xFF101216);
        graphics.fill(panelX + 1, catY + CATEGORY_BAR_HEIGHT - 1, panelX + panelWidth - 1, catY + CATEGORY_BAR_HEIGHT,
                SandboxTheme.BORDER_MUTED);

        // Module row cards
        int listStartY = panelY + HEADER_HEIGHT + CATEGORY_BAR_HEIGHT + 8;
        int cardX = panelX + 12;
        int cardW = panelWidth - 24;
        for (int i = 0; i < sandboxModules.size(); i++) {
            SandboxModule module = sandboxModules.get(i);
            int rowY = listStartY + i * (ROW_HEIGHT + ROW_GAP);

            graphics.fillGradient(cardX, rowY, cardX + cardW, rowY + ROW_HEIGHT,
                    SandboxTheme.CARD_BG_TOP, SandboxTheme.CARD_BG_BOTTOM);
            graphics.outline(cardX, rowY, cardW, ROW_HEIGHT,
                    module.isEnabled() ? SandboxTheme.BORDER_HOVER : SandboxTheme.BORDER_MUTED);

            // Subtle left status strip
            graphics.fill(cardX + 1, rowY + 1, cardX + 3, rowY + ROW_HEIGHT - 1,
                    module.isEnabled() ? SandboxTheme.BORDER_ACCENT : SandboxTheme.BORDER_MUTED);
        }

        // Footer divider
        int footerY = panelY + panelHeight - FOOTER_HEIGHT;
        graphics.fill(panelX + 1, footerY, panelX + panelWidth - 1, footerY + 1, SandboxTheme.BORDER_MUTED);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        // Header text
        SandboxRenderUtils.drawText(graphics, this.font, "TUNTUN'S CLIENT",
                panelX + 14, panelY + 8, SandboxTheme.TEXT_PRIMARY, false);
        SandboxRenderUtils.drawText(graphics, this.font, "SANDBOX MODULE MENU",
                panelX + 14, panelY + 19, SandboxTheme.TEXT_MUTED, false);

        // Category bar text (only one section: "sandbox")
        int catY = panelY + HEADER_HEIGHT;
        SandboxRenderUtils.drawText(graphics, this.font, "SECTION // sandbox",
                panelX + 14, catY + 8, SandboxTheme.TEXT_SECONDARY, false);

        int activeCount = ModuleManager.getInstance().getEnabledCount(SandboxModule.CATEGORY_SANDBOX);
        String countText = activeCount + " / " + sandboxModules.size() + " ACTIVE";
        int countW = this.font.width(countText);
        SandboxRenderUtils.drawText(graphics, this.font, countText,
                panelX + panelWidth - countW - 14, catY + 8, SandboxTheme.TEXT_MUTED, false);

        // Module row labels (trimmed to fit cleanly left of any toggle button or card border)
        int listStartY = panelY + HEADER_HEIGHT + CATEGORY_BAR_HEIGHT + 8;
        int textX = panelX + 22;
        int cardRight = panelX + panelWidth - 12;
        for (int i = 0; i < sandboxModules.size(); i++) {
            SandboxModule module = sandboxModules.get(i);
            int rowY = listStartY + i * (ROW_HEIGHT + ROW_GAP);
            int rightLimit = module.isAlwaysOn()
                    ? (cardRight - 10)
                    : (panelX + panelWidth - TOGGLE_WIDTH - 26);
            int maxTextWidth = Math.max(40, rightLimit - textX);

            SandboxRenderUtils.drawTrimmedText(graphics, this.font, module.getName(),
                    textX, rowY + 8, maxTextWidth, SandboxTheme.TEXT_PRIMARY, false);
            SandboxRenderUtils.drawTrimmedText(graphics, this.font, module.getDescription(),
                    textX, rowY + 20, maxTextWidth, SandboxTheme.TEXT_MUTED, false);
        }

        // Footer status text (trimmed so it never overlaps the Close button)
        int footerMaxWidth = Math.max(40, (panelX + panelWidth - CLOSE_WIDTH - 20) - (panelX + 14));
        SandboxRenderUtils.drawTrimmedText(graphics, this.font, "HUDs & game screens remain vanilla",
                panelX + 14, panelY + panelHeight - 21, footerMaxWidth, SandboxTheme.TEXT_MUTED, false);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (TunTunClientMod.openSandboxMenuKey.matches(event) || event.key() == InputConstants.KEY_RSHIFT) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
