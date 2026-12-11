package com.tuntun.client.mixin;

import com.tuntun.client.ui.screen.SandboxTitleScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Replaces vanilla TitleScreen with SandboxTitleScreen whenever Gui opens the Main Menu.
 */
@Mixin(Gui.class)
public abstract class GuiScreenMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen tuntun$replaceTitleScreen(Screen screen) {
        if (screen instanceof TitleScreen) {
            return new SandboxTitleScreen();
        }
        return screen;
    }
}
