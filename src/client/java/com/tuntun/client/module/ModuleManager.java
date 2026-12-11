package com.tuntun.client.module;

import com.tuntun.client.module.impl.MinimalTelemetryModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Central registry for SandboxModule instances displayed in the Right Shift menu.
 */
public final class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();

    private final List<SandboxModule> modules = new ArrayList<>();
    private boolean initialized = false;

    private ModuleManager() {
    }

    public static ModuleManager getInstance() {
        return INSTANCE;
    }

    public void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        // Register modules for the "sandbox" section here.
        register(new MinimalTelemetryModule());
    }

    public void register(SandboxModule module) {
        modules.add(module);
    }

    public List<SandboxModule> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<SandboxModule> getModulesByCategory(String category) {
        List<SandboxModule> result = new ArrayList<>();
        for (SandboxModule module : modules) {
            if (module.getCategory().equalsIgnoreCase(category)) {
                result.add(module);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public int getEnabledCount(String category) {
        int count = 0;
        for (SandboxModule module : modules) {
            if (module.getCategory().equalsIgnoreCase(category) && module.isEnabled()) {
                count++;
            }
        }
        return count;
    }
}
