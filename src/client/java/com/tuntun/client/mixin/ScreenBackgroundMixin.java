package com.tuntun.client.mixin;

import com.tuntun.client.ui.SandboxRenderUtils;
import com.tuntun.client.ui.SandboxTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restyles ONLY the Multiplayer Menu (JoinMultiplayerScreen) background in the black-and-grey
 * sandbox aesthetic while preserving all vanilla server list, ping, and button functionality.
 */
@Mixin(Screen.class)
public abstract class ScreenBackgroundMixin {
    // [VERIFY 26.3] Confirm Screen#extractBackground(GuiGraphicsExtractor, int, int, float)
    // in ./gradlew genSources (targets Screen directly so subclasses inheriting it are always covered).
    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void tuntun$renderSandboxMultiplayerBackground(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        if (!((Object) this instanceof JoinMultiplayerScreen screen)) {
            return;
        }

        int width = screen.width;
        int height = screen.height;

        SandboxRenderUtils.drawSandboxBackdrop(graphics, width, height);

        // Top header bar frame
        SandboxRenderUtils.drawPanel(graphics, 12, 6, width - 24, 24, false);
        SandboxRenderUtils.drawHeaderBar(graphics, 13, 7, width - 26, 22);

        // Framed container behind the vanilla ServerSelectionList
        int listHeight = Math.max(40, height - 98);
        SandboxRenderUtils.drawPanel(graphics, 12, 33, width - 24, listHeight, false);

        // Bottom button tray frame
        SandboxRenderUtils.drawPanel(graphics, 12, height - 62, width - 24, 54, true);
        graphics.fill(13, height - 61, width - 13, height - 60, SandboxTheme.INNER_SHEEN);

        ci.cancel();
    }
}
