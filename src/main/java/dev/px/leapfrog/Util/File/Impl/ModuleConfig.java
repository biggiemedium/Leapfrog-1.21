package dev.px.leapfrog.Util.File.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Util.File.File;

import com.google.gson.JsonObject;
import java.awt.Color;

/**
 * Module configuration manager for saving and loading module settings
 *
 * @author biggiemedium
 * @created 2025-03-02 04:46:10
 */
public class ModuleConfig extends File {

    /**
     * Creates a new module configuration
     */
    public ModuleConfig() {
        super("Modules", "settings");
    }

    @Override
    public void save() {
        for (Module module : Leapfrog.MODULE) {
            JsonObject moduleJson = new JsonObject();
            JsonObject settingsJson = new JsonObject();

            moduleJson.addProperty("enabled", module.isToggled());
            moduleJson.addProperty("visible", module.isDrawn());

            int index = 0;
            for (Setting<?> setting : module.getSettings()) {
                index++;
                JsonObject valueJson = new JsonObject();
                saveSettingValue(valueJson, setting);
                settingsJson.add(setting.getName() + "*" + index, valueJson);
            }

            moduleJson.add("settings", settingsJson);
            config.add(module.getName(), moduleJson);
        }

        write();
    }

    /**
     * Saves a setting value to the provided JSON object
     *
     * @param valueJson JSON object to write the setting value to
     * @param setting Setting to save
     */
    private void saveSettingValue(JsonObject valueJson, Setting<?> setting) {
        try {
            if (setting instanceof ModeSetting) {
                Mode<?> mode = ((ModeSetting) setting).getValue();
                if (mode != null) {
                    valueJson.addProperty("value", mode.getName());
                }
            }
            else if (setting instanceof BooleanSetting) {
                valueJson.addProperty("value", ((BooleanSetting) setting).getValue());
            }
            else if (setting instanceof NumberSetting) {
                valueJson.addProperty("value", ((NumberSetting) setting).getValue());
            }
            else if (setting instanceof BoundNumberSetting) {
                BoundNumberSetting boundSetting = (BoundNumberSetting) setting;
                valueJson.addProperty("first", boundSetting.getValue().doubleValue());
                valueJson.addProperty("second", boundSetting.getSecondValue());
            }
            else if (setting instanceof ColorSetting) {
                Color color = ((ColorSetting) setting).getValue();
                valueJson.addProperty("red", color.getRed());
                valueJson.addProperty("green", color.getGreen());
                valueJson.addProperty("blue", color.getBlue());
                valueJson.addProperty("alpha", color.getAlpha());
            }
            else if (setting instanceof ListSetting && !(setting instanceof ModeSetting)) {
                ListSetting<?> listSetting = (ListSetting<?>) setting;
                Object value = listSetting.getValue();
                if (value != null) {
                    valueJson.addProperty("value", String.valueOf(value));
                }
            }
            else if (setting instanceof StringSetting) {
                String value = ((StringSetting) setting).getValue();
                value = value.replace("%", "<percentsign>");
                valueJson.addProperty("value", value);
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void load() {
        if (config == null) {
            save();
            return;
        }

        /**
         * First load settings and visible state
         */
        for (Module module : Leapfrog.MODULE) {
            if (!config.has(module.getName())) continue;

            JsonObject moduleJson = config.getAsJsonObject(module.getName());

            if (moduleJson.has("visible")) {
                module.setDrawn(moduleJson.get("visible").getAsBoolean());
            }

            if (moduleJson.has("settings")) {
                JsonObject settingsJson = moduleJson.getAsJsonObject("settings");
                int index = 0;
                for (Setting<?> setting : module.getSettings()) {
                    index++;
                    String key = setting.getName() + "*" + index;
                    if (settingsJson.has(key)) {
                        loadSettingValue(settingsJson.getAsJsonObject(key), setting);
                    }
                }
            }
        }

        /**
         * Then handle module toggling after all settings are loaded
         */
        for (Module module : Leapfrog.MODULE) {
            if (!config.has(module.getName())) continue;

            JsonObject moduleJson = config.getAsJsonObject(module.getName());
            if (moduleJson.has("enabled")) {
                boolean shouldBeEnabled = moduleJson.get("enabled").getAsBoolean();
                if (shouldBeEnabled != module.isToggled()) {
                    toggleModule(module, shouldBeEnabled);
                }
            }
        }
    }

    /**
     * Loads a setting value from the provided JSON object
     *
     * @param valueJson JSON object containing the setting value
     * @param setting Setting to load the value into
     */
    private void loadSettingValue(JsonObject valueJson, Setting<?> setting) {
        try {
            if (setting instanceof ModeSetting) {
                ModeSetting modeSetting = (ModeSetting) setting;
                if (valueJson.has("value")) {
                    String modeName = valueJson.get("value").getAsString();
                    for (Mode<?> mode : modeSetting.getModes()) {
                        if (mode.getName().equals(modeName)) {
                            modeSetting.update(mode);
                            break;
                        }
                    }
                }
            }
            else if (setting instanceof BooleanSetting) {
                if (valueJson.has("value")) {
                    ((BooleanSetting) setting).setValue(valueJson.get("value").getAsBoolean());
                }
            }
            else if (setting instanceof NumberSetting) {
                if (valueJson.has("value")) {
                    ((NumberSetting) setting).setValue(valueJson.get("value").getAsDouble());
                }
            }
            else if (setting instanceof BoundNumberSetting) {
                BoundNumberSetting boundSetting = (BoundNumberSetting) setting;
                if (valueJson.has("first") && valueJson.has("second")) {
                    boundSetting.setValue(valueJson.get("first").getAsDouble());
                    boundSetting.setSecondValue(valueJson.get("second").getAsDouble());
                }
            }
            else if (setting instanceof ColorSetting) {
                if (valueJson.has("red") && valueJson.has("green") &&
                        valueJson.has("blue") && valueJson.has("alpha")) {
                    Color color = new Color(
                            valueJson.get("red").getAsInt(),
                            valueJson.get("green").getAsInt(),
                            valueJson.get("blue").getAsInt(),
                            valueJson.get("alpha").getAsInt()
                    );
                    ((ColorSetting) setting).setValue(color);
                }
            }
            else if (setting instanceof ListSetting && !(setting instanceof ModeSetting)) {
                ListSetting<?> listSetting = (ListSetting<?>) setting;
                if (valueJson.has("value")) {
                    String valueName = valueJson.get("value").getAsString();
                    for (Object mode : listSetting.getModes()) {
                        if (String.valueOf(mode).equals(valueName)) {
                            try {
                                listSetting.setValueAsObject(mode);
                            } catch (Exception e) {
                                try {
                                    @SuppressWarnings("unchecked")
                                    ListSetting<Object> rawSetting = (ListSetting<Object>) listSetting;
                                    rawSetting.setValue(mode);
                                } catch (Exception ignored) {}
                            }
                            break;
                        }
                    }
                }
            }
            else if (setting instanceof StringSetting) {
                if (valueJson.has("value")) {
                    String value = valueJson.get("value").getAsString();
                    value = value.replace("<percentsign>", "%");
                    ((StringSetting) setting).setValue(value);
                }
            }
        } catch (Exception ignored) {}
    }

    /**
     * Toggle a module to the specified state
     *
     * @param module Module to toggle
     * @param shouldBeEnabled Whether the module should be enabled
     */
    private void toggleModule(Module module, boolean shouldBeEnabled) {
        try {
            module.setToggled(shouldBeEnabled);
        } catch (Exception ignored) {}
    }
}