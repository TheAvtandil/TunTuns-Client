package com.tuntun.client.ui.widget;

import com.tuntun.client.ui.SandboxRenderUtils;
import com.tuntun.client.ui.SandboxTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Custom black-and-grey sandbox button widget used on SandboxTitleScreen and SandboxModMenuScreen.
 */
public class SandboxButton extends AbstractButton {
    private final Consumer<SandboxButton> pressHandler;
    private String badgeText;
    private boolean highlighted;
    private boolean readOnly;

    public SandboxButton(
            int x,
            int y,
            int width,
            int height,
            Component message,
            Consumer<SandboxButton> pressHandler
    ) {
        this(x, y, width, height, message, null, false, pressHandler);
    }

    public SandboxButton(
            int x,
            int y,
            int width,
            int height,
            Component message,
            String badgeText,
            boolean highlighted,
            Consumer<SandboxButton> pressHandler
    ) {
        super(x, y, width, height, message);
        this.badgeText = badgeText;
        this.highlighted = highlighted;
        this.pressHandler = pressHandler;
    }

    public void setBadgeText(String badgeText) {
        this.badgeText = badgeText;
    }

    public void setHighlighted(boolean highlighted) {
        this.highlighted = highlighted;
    }

    public void setReadOnly(boolean readOnly) {
        this.readOnly = readOnly;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        // [VERIFY 26.3] Confirm AbstractButton#onPress(InputWithModifiers) signature in ./gradlew genSources.
        if (readOnly) {
            return;
        }
        if (pressHandler != null) {
            pressHandler.accept(this);
        }
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        // [VERIFY 26.3] Confirm AbstractButton overrides extractContents vs extractWidgetRenderState in 26.3.
        boolean hovered = !this.readOnly && this.isHoveredOrFocused();
        SandboxRenderUtils.drawButtonSurface(
                graphics,
                this.getX(),
                this.getY(),
                this.getWidth(),
                this.getHeight(),
                hovered,
                this.active,
                this.highlighted
        );

        Font font = Minecraft.getInstance().font;
        int textColor = !this.active ? SandboxTheme.TEXT_DISABLED
                : (hovered || highlighted ? SandboxTheme.TEXT_PRIMARY : SandboxTheme.TEXT_SECONDARY);
        int textY = this.getY() + (this.getHeight() - font.lineHeight) / 2;

        if (badgeText != null && !badgeText.isEmpty()) {
            // Left-aligned label + right-aligned tag badge
            SandboxRenderUtils.drawText(graphics, font, this.getMessage(), this.getX() + 10, textY, textColor, false);
            int badgeWidth = font.width(badgeText);
            int badgeColor = highlighted ? SandboxTheme.TEXT_ENABLED : SandboxTheme.TEXT_MUTED;
            SandboxRenderUtils.drawText(
                    graphics,
                    font,
                    badgeText,
                    this.getX() + this.getWidth() - badgeWidth - 10,
                    textY,
                    badgeColor,
                    false
            );
        } else {
            SandboxRenderUtils.drawCenteredText(
                    graphics,
                    font,
                    this.getMessage(),
                    this.getX() + (this.getWidth() / 2),
                    textY,
                    textColor,
                    false
            );
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        // [VERIFY 26.3] Confirm defaultButtonNarrationText(NarrationElementOutput) in AbstractWidget.
        this.defaultButtonNarrationText(narrationElementOutput);
    }
}
