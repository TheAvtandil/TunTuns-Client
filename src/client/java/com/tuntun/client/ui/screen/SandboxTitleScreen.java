package com.tuntun.client.ui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.tuntun.client.TunTunClientMod;
import com.tuntun.client.ui.SandboxRenderUtils;
import com.tuntun.client.ui.SandboxTheme;
import com.tuntun.client.ui.widget.SandboxButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * Custom black-and-grey sandbox Main Menu replacing vanilla TitleScreen.
 */
public class SandboxTitleScreen extends Screen {
    private static final int RAIL_WIDTH = 204;
    private static final int RAIL_HEIGHT = 216;

    private int railX;
    private int railY;

    public SandboxTitleScreen() {
        super(Component.literal(TunTunClientMod.CLIENT_NAME));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        super.init();

        this.railX = (this.width - RAIL_WIDTH) / 2;
        this.railY = (this.height - RAIL_HEIGHT) / 2;

        int btnX = this.railX + 12;
        int btnWidth = RAIL_WIDTH - 24;
        int btnHeight = 22;
        int startY = this.railY + 46;
        int stepY = 27;

        addRenderableWidget(new SandboxButton(
                btnX, startY, btnWidth, btnHeight,
                Component.literal("Singleplayer"),
                btn -> this.minecraft.gui.setScreen(new SelectWorldScreen(this))
        ));

        addRenderableWidget(new SandboxButton(
                btnX, startY + stepY, btnWidth, btnHeight,
                Component.literal("Multiplayer"),
                btn -> this.minecraft.gui.setScreen(new JoinMultiplayerScreen(this))
        ));

        addRenderableWidget(new SandboxButton(
                btnX, startY + (stepY * 2), btnWidth, btnHeight,
                Component.literal("TunTun's Client"),
                null,
                true,
                btn -> this.minecraft.gui.setScreen(new SandboxModMenuScreen(this))
        ));

        addRenderableWidget(new SandboxButton(
                btnX, startY + (stepY * 3), btnWidth, btnHeight,
                Component.literal("Options"),
                btn -> this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options))
        ));

        // Subtle divider gap before Quit
        addRenderableWidget(new SandboxButton(
                btnX, startY + (stepY * 4) + 12, btnWidth, btnHeight,
                Component.literal("Quit Game"),
                btn -> this.minecraft.stop()
        ));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        // [VERIFY 26.3] Confirm Screen#extractBackground signature and that Screen#extractRenderState invokes it.
        SandboxRenderUtils.drawSandboxBackdrop(graphics, this.width, this.height);

        // Left command rail panel
        SandboxRenderUtils.drawPanel(graphics, railX, railY, RAIL_WIDTH, RAIL_HEIGHT, true);
        SandboxRenderUtils.drawHeaderBar(graphics, railX + 1, railY + 1, RAIL_WIDTH - 2, 32);

        // Subtle horizontal divider above Quit button
        int dividerY = railY + 46 + (27 * 4) + 4;
        graphics.fill(railX + 12, dividerY, railX + RAIL_WIDTH - 12, dividerY + 1, SandboxTheme.BORDER_MUTED);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        // Rail header typography
        String mcVersion = TunTunClientMod.getMinecraftVersion();
        String clientVersion = TunTunClientMod.getClientVersion();

        SandboxRenderUtils.drawText(graphics, this.font, "TUNTUN'S CLIENT",
                railX + 12, railY + 9, SandboxTheme.TEXT_PRIMARY, false);
        SandboxRenderUtils.drawText(graphics, this.font, "SANDBOX // MC " + mcVersion,
                railX + 12, railY + 20, SandboxTheme.TEXT_MUTED, false);

        // Subtle bottom-left build watermark (reads live mod_version from fabric.mod.json / gradle.properties)
        SandboxRenderUtils.drawText(graphics, this.font,
                TunTunClientMod.CLIENT_NAME + " " + clientVersion + " • Fabric " + mcVersion,
                10, this.height - 16, SandboxTheme.TEXT_MUTED, false);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (TunTunClientMod.openSandboxMenuKey.matches(event) || event.key() == InputConstants.KEY_RSHIFT) {
            this.minecraft.gui.setScreen(new SandboxModMenuScreen(this));
            return true;
        }
        return super.keyPressed(event);
    }
}
