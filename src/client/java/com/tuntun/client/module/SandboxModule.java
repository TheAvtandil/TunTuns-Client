package com.tuntun.client.module;

/**
 * Base class for toggleable modules inside TunTun's Client.
 */
public abstract class SandboxModule {
    public static final String CATEGORY_SANDBOX = "sandbox";

    private final String id;
    private final String name;
    private final String description;
    private final String category;
    private final boolean alwaysOn;
    private boolean enabled;

    protected SandboxModule(String id, String name, String description) {
        this(id, name, description, CATEGORY_SANDBOX, false, false);
    }

    protected SandboxModule(String id, String name, String description, String category, boolean defaultEnabled) {
        this(id, name, description, category, defaultEnabled, false);
    }

    protected SandboxModule(
            String id,
            String name,
            String description,
            String category,
            boolean defaultEnabled,
            boolean alwaysOn
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.alwaysOn = alwaysOn;
        this.enabled = alwaysOn || defaultEnabled;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public boolean isAlwaysOn() {
        return alwaysOn;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        if (alwaysOn) {
            return;
        }
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        if (alwaysOn && !enabled) {
            return;
        }
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    protected void onEnable() {
        // Override in subclasses when module behavior is added.
    }

    protected void onDisable() {
        // Override in subclasses when module behavior is added.
    }
}
