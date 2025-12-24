package dev.px.leapfrog. Util. File. Impl;

import com.google.gson.JsonObject;
import dev.px.leapfrog. Leapfrog;
import dev. px.leapfrog.Manager. Notification. NotificationRegisterManager;
import dev.px. leapfrog.Setting. Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog. Util.File.File;

/**
 * Notification configuration manager for saving and loading notification settings
 *
 * @author PX
 * @created 2025-12-24
 */
public class NotificationConfig extends File {

    /**
     * Creates a new notification configuration
     */
    public NotificationConfig() {
        super("Notifications", "settings");
    }

    @Override
    public void save() {
        NotificationRegisterManager manager = Leapfrog.NOTIFICATION.getRegisterManager();
        if (manager == null) return;

        JsonObject notificationJson = new JsonObject();
        JsonObject settingsJson = new JsonObject();

        // Save all settings
        for (Setting<?> setting : manager.getSettings()) {
            if (setting instanceof BooleanSetting) {
                BooleanSetting boolSetting = (BooleanSetting) setting;
                settingsJson.addProperty(setting. getName(), boolSetting.getValue());
            }
        }

        notificationJson.add("settings", settingsJson);
        config.add("NotificationRegisterManager", notificationJson);

        write();
    }

    @Override
    public void load() {
        if (config == null) {
            save();
            return;
        }

        NotificationRegisterManager manager = Leapfrog.NOTIFICATION.getRegisterManager();
        if (manager == null) return;

        if (! config.has("NotificationRegisterManager")) return;

        JsonObject notificationJson = config.getAsJsonObject("NotificationRegisterManager");

        if (notificationJson.has("settings")) {
            JsonObject settingsJson = notificationJson.getAsJsonObject("settings");

            // Load all settings
            for (Setting<?> setting : manager.getSettings()) {
                if (settingsJson.has(setting.getName())) {
                    if (setting instanceof BooleanSetting) {
                        BooleanSetting boolSetting = (BooleanSetting) setting;
                        try {
                            boolSetting.setValue(settingsJson.get(setting.getName()).getAsBoolean());
                        } catch (Exception e) {
                            // Silent fail for individual settings
                        }
                    }
                }
            }
        }
    }
}