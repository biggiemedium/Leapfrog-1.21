package dev.px.leapfrog.Setting;

import dev.px.leapfrog.Util.Global;
import java.util.ArrayList;
import java.util.List;

/**
 * @author biggiemedium
 * @created 2025-02-22
 */
public abstract class SettingHolder implements Global {

    protected List<Setting<?>> settings;
    protected boolean toggled;

    public SettingHolder() {
        this.settings = new ArrayList<>();
        this.toggled = false;
    }

    /**
     * Creates and registers a new setting
     * @param setting The setting to register
     * @return The registered setting
     */
    protected <T> Setting<T> create(Setting<T> setting) {
        this.settings.add(setting);
        return setting;
    }

    /**
     * Gets a setting by its name
     * @param name The name of the setting
     * @return The setting if found, null otherwise
     */
    @SuppressWarnings("unchecked")
    public <T> Setting<T> getSetting(String name) {
        return (Setting<T>) settings.stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public List<Setting<?>> getSettings() {
        return settings;
    }

    public boolean isToggled() {
        return toggled;
    }

    public void setToggled(boolean toggled) {
        this.toggled = toggled;
        if(this.toggled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        this.toggled = !this.toggled;
        if(this.toggled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    protected void onEnable() {

    }

    protected void onDisable() {
        
    }
}