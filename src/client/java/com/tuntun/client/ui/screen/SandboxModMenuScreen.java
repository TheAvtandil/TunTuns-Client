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

        this.panelWidth = Math.min(380, this.width - 32);
        int contentHeight = Math.max(1, sandboxModules.size()) * (ROW_HEIGHT + ROW_GAP) + 10;
        this.panelHeight = HEADER_HEIGHT + CATEGORY_BAR_HEIGHT + contentHeight + FOOTER_HEIGHT;
        this.panelX = (this.width - this.panelWidth) / 2;
        this.panelY = (this.height - this.panelHeight) / 2;

        int listStartY = this.panelY + HEADER_HEIGHT + CATEGORY_BAR_HEIGHT + 8;
        int toggleWidth = 82;
        int toggleHeight = 20;

        for (int i = 0; i < sandboxModules.size(); i++) {
            SandboxModule module = sandboxModules.get(i);
            int rowY = listStartY + i * (ROW_HEIGHT + ROW_GAP);
            int btnX = this.panelX + this.panelWidth - toggleWidth - 18;
            int btnY = rowY + (ROW_HEIGHT - toggleHeight) / 2;

            boolean alwaysOn = module.isAlwaysOn();
            SandboxButton toggleButton = new SandboxButton(
                    btnX,
                    btnY,
                    toggleWidth,
                    toggleHeight,
                    Component.literal(alwaysOn ? "ALWAYS ON" : (module.isEnabled() ? "ENABLED" : "DISABLED")),
                    null,
                    module.isEnabled(),
                    button -> {
                        if (!module.isAlwaysOn()) {
                            module.toggle();
                            button.setMessage(Component.literal(module.isEnabled() ? "ENABLED" : "DISABLED"));
                            button.setHighlighted(module.isEnabled());
                        }
                    }
            );
            toggleButton.setReadOnly(alwaysOn);
            addRenderableWidget(toggleButton);
        }

        // Footer Close button
        int closeWidth = 90;
        addRenderableWidget(new SandboxButton(
                this.panelX + this.panelWidth - closeWidth - 12,
                this.panelY + this.panelHeight - 27,
                closeWidth,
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

        // Module row labels
        int listStartY = panelY + HEADER_HEIGHT + CATEGORY_BAR_HEIGHT + 8;
        for (int i = 0; i < sandboxModules.size(); i++) {
            SandboxModule module = sandboxModules.get(i);
            int rowY = listStartY + i * (ROW_HEIGHT + ROW_GAP);

            SandboxRenderUtils.drawText(graphics, this.font, module.getName(),
                    panelX + 22, rowY + 8, SandboxTheme.TEXT_PRIMARY, false);
            SandboxRenderUtils.drawText(graphics, this.font, module.getDescription(),
                    panelX + 22, rowY + 20, SandboxTheme.TEXT_MUTED, false);
        }

        // Footer status text
        SandboxRenderUtils.drawText(graphics, this.font, "HUDs & game screens remain vanilla",
                panelX + 14, panelY + panelHeight - 21, SandboxTheme.TEXT_MUTED, false);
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
