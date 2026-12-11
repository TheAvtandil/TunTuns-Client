package com.tuntun.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tuntun.client.module.ModuleManager;
import com.tuntun.client.ui.screen.SandboxModMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-only entrypoint for TunTun's Client.
 */
public final class TunTunClientMod implements ClientModInitializer {
    public static final String MOD_ID = "tuntuns-client";
    public static final String CLIENT_NAME = "TunTun's Client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // [VERIFY 26.3] Confirm KeyMapping.Category.register(Identifier) and Identifier.fromNamespaceAndPath
    // in local decompiled sources (./gradlew genSources).
    public static final KeyMapping.Category SANDBOX_KEY_CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "sandbox"));

    public static KeyMapping openSandboxMenuKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.getInstance().init();

        openSandboxMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.tuntuns-client.open_sandbox_menu",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT,
                SANDBOX_KEY_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
        LOGGER.info("{} initialized (client-only sandbox UI).", CLIENT_NAME);
    }

    private void onEndClientTick(Minecraft client) {
        while (openSandboxMenuKey.consumeClick()) {
            toggleSandboxMenu(client);
        }
    }

    public static void toggleSandboxMenu(Minecraft client) {
        if (client.gui.screen() instanceof SandboxModMenuScreen menuScreen) {
            menuScreen.onClose();
            return;
        }
        client.gui.setScreen(new SandboxModMenuScreen(client.gui.screen()));
    }

    public static String getClientVersion() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    public static String getMinecraftVersion() {
        return FabricLoader.getInstance()
                .getModContainer("minecraft")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("26.3");
    }
}
