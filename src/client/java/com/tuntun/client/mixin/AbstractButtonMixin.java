package com.tuntun.client.mixin;

import com.tuntun.client.ui.SandboxRenderUtils;
import com.tuntun.client.ui.SandboxTheme;
import com.tuntun.client.ui.widget.SandboxButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restyles vanilla buttons ONLY when displayed on JoinMultiplayerScreen.
 * All other screens (inventories, chests, crafting, options, pause) remain completely vanilla.
 */
@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin {
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void tuntun$renderSandboxMultiplayerButton(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        AbstractButton self = (AbstractButton) (Object) this;
        if (self instanceof SandboxButton) {
            return;
        }
        if (!(Minecraft.getInstance().gui.screen() instanceof JoinMultiplayerScreen)) {
            return;
        }

        boolean hovered = self.isHoveredOrFocused();
        SandboxRenderUtils.drawButtonSurface(
                graphics,
                self.getX(),
                self.getY(),
                self.getWidth(),
                self.getHeight(),
                hovered,
                self.active,
                false
        );

        Font font = Minecraft.getInstance().font;
        int textColor = !self.active ? SandboxTheme.TEXT_DISABLED
                : (hovered ? SandboxTheme.TEXT_PRIMARY : SandboxTheme.TEXT_SECONDARY);
        int textY = self.getY() + (self.getHeight() - font.lineHeight) / 2;

        SandboxRenderUtils.drawCenteredText(
                graphics,
                font,
                self.getMessage(),
                self.getX() + (self.getWidth() / 2),
                textY,
                textColor,
                false
        );

        ci.cancel();
    }
}
