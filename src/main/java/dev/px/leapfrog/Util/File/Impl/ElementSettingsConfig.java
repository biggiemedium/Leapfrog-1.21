package dev.px.leapfrog.Util.File.Impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Hud.API.HUDEditorSettings;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.File.File;

import java.awt.Color;
import java.util.List;

/**
 * Configuration manager for centralized HUD editor settings
 *
 * @author PX
 */
public class ElementSettingsConfig extends File {

    public ElementSettingsConfig() {
        super("HUDConfig", "HUD");
    }

    @Override
    public void save() {
        HUDEditorSettings hudSettings = Leapfrog.ELEMENT.getHudEditorSettings();
        JsonObject hudSettingsJson = new JsonObject();

        // Save all HUD editor settings
        for (Setting<?> setting : hudSettings.getSettings()) {
            JsonObject settingJson = new JsonObject();
            saveSettingValue(settingJson, setting);
            hudSettingsJson.add(setting.getName(), settingJson);
        }

        config.add("hudSettings", hudSettingsJson);
        write();
    }

    /**
     * Saves a setting value to the provided JSON object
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
            else if (setting instanceof BindSetting) {
                Bind bind = ((BindSetting) setting).getValue();
                valueJson.addProperty("key", bind.getBind());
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

            // Save sub-settings
            List<Setting<?>> subSettings = setting.getSubValues();
            if (subSettings != null && !subSettings.isEmpty()) {
                JsonObject subSettingsJson = new JsonObject();
                for (Setting<?> subSetting : subSettings) {
                    JsonObject subValueJson = new JsonObject();
                    saveSettingValue(subValueJson, subSetting);
                    subSettingsJson.add(subSetting.getName(), subValueJson);
                }
                valueJson.add("subSettings", subSettingsJson);
            }
        } catch (Exception ignored) {
            // Silent fail for individual settings
        }
    }

    @Override
    public void load() {
        if (config == null) {
            save();
            return;
        }

        if (!config.has("hudSettings")) return;

        HUDEditorSettings hudSettings = Leapfrog.ELEMENT.getHudEditorSettings();
        JsonObject hudSettingsJson = config.getAsJsonObject("hudSettings");

        // Load all HUD editor settings
        for (Setting<?> setting : hudSettings.getSettings()) {
            if (hudSettingsJson.has(setting.getName())) {
                JsonElement settingElement = hudSettingsJson.get(setting.getName());

                // Check if this is old or new format
                if (settingElement.isJsonObject()) {
                    // New format (JsonObject)
                    loadSettingValue(settingElement.getAsJsonObject(), setting);
                } else {
                    // Old format (direct primitive value)
                    loadSettingValueLegacy(hudSettingsJson, setting);
                }
            }
        }
    }

    /**
     * Loads a setting value from the old format
     */
    private void loadSettingValueLegacy(JsonObject settingsJson, Setting<?> setting) {
        String settingName = setting.getName();

        try {
            if (setting instanceof BooleanSetting && settingsJson.has(settingName)) {
                ((BooleanSetting) setting).setValue(settingsJson.get(settingName).getAsBoolean());
            }
            else if (setting instanceof NumberSetting && settingsJson.has(settingName)) {
                ((NumberSetting) setting).setValue(settingsJson.get(settingName).getAsDouble());
            }
            else if (setting instanceof BoundNumberSetting) {
                if (settingsJson.has(settingName + "_first") && settingsJson.has(settingName + "_second")) {
                    double first = settingsJson.get(settingName + "_first").getAsDouble();
                    double second = settingsJson.get(settingName + "_second").getAsDouble();
                    ((BoundNumberSetting) setting).setValue(first);
                    ((BoundNumberSetting) setting).setSecondValue(second);
                }
            }
            else if (setting instanceof BindSetting && settingsJson.has(settingName)) {
                ((BindSetting) setting).getValue().setBind(settingsJson.get(settingName).getAsInt());
            }
            else if (setting instanceof ColorSetting && settingsJson.has(settingName + "_Color")) {
                JsonObject colorJson = settingsJson.getAsJsonObject(settingName + "_Color");
                int red = colorJson.get("red").getAsInt();
                int green = colorJson.get("green").getAsInt();
                int blue = colorJson.get("blue").getAsInt();
                int alpha = colorJson.get("alpha").getAsInt();
                ((ColorSetting) setting).setValue(new Color(red, green, blue, alpha));
            }
            else if (setting instanceof ModeSetting && settingsJson.has(settingName)) {
                ModeSetting modeSetting = (ModeSetting) setting;
                String modeName = settingsJson.get(settingName).getAsString();
                for (Mode<?> mode : modeSetting.getModes()) {
                    if (mode.getName().equals(modeName)) {
                        modeSetting.update(mode);
                        break;
                    }
                }
            }
            else if (setting instanceof ListSetting && !(setting instanceof ModeSetting)) {
                if (settingsJson.has(settingName)) {
                    String valueName = settingsJson.get(settingName).getAsString();
                    ListSetting<?> listSetting = (ListSetting<?>) setting;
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
            else if (setting instanceof StringSetting && settingsJson.has(settingName)) {
                String value = settingsJson.get(settingName).getAsString();
                value = value.replace("<percentsign>", "%");
                ((StringSetting) setting).setValue(value);
            }
        } catch (Exception ignored) {
            // Silent fail for individual settings
        }
    }

    /**
     * Loads a setting value from the provided JSON object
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
            else if (setting instanceof BindSetting) {
                if (valueJson.has("key")) {
                    int key = valueJson.get("key").getAsInt();
                    ((BindSetting) setting).setValue(new Bind(key));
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

            // Load sub-settings
            if (valueJson.has("subSettings")) {
                JsonObject subSettingsJson = valueJson.getAsJsonObject("subSettings");
                List<Setting<?>> subSettings = setting.getSubValues();

                if (subSettings != null) {
                    for (Setting<?> subSetting : subSettings) {
                        if (subSettingsJson.has(subSetting.getName()) &&
                                subSettingsJson.get(subSetting.getName()).isJsonObject()) {
                            loadSettingValue(subSettingsJson.getAsJsonObject(subSetting.getName()), subSetting);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // Silent fail for individual settings
        }
    }
}