package com.tuntun.client.module.impl;

import com.tuntun.client.TunTunClientMod;
import com.tuntun.client.module.SandboxModule;

/**
 * Always-on example module in the "sandbox" section so active module state is clearly visible.
 * Intentionally performs no in-game HUD or screen changes.
 */
public final class MinimalTelemetryModule extends SandboxModule {
    public MinimalTelemetryModule() {
        super(
                "sandbox_telemetry",
                "Sandbox Telemetry",
                "Always-on sandbox reference module (cannot be toggled off).",
                CATEGORY_SANDBOX,
                true,
                true
        );
    }

    @Override
    protected void onEnable() {
        TunTunClientMod.LOGGER.debug("Module '{}' enabled.", getName());
    }

    @Override
    protected void onDisable() {
        TunTunClientMod.LOGGER.debug("Module '{}' disabled.", getName());
    }
}
