package dev.px.leapfrog.Util.File.Impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.File.File;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

import java.awt.Color;
import java.util.List;

/**
 * Configuration manager for HUD elements
 *
 * @author biggiemedium
 */
public class ElementConfig extends File {

    public ElementConfig() {
        super("Elements", "HUD");
    }

    @Override
    public void save() {
        for (Element element : Leapfrog.ELEMENT) {
            JsonObject elementJson = new JsonObject();
            JsonObject settingsJson = new JsonObject();

            // Save basic element properties
            elementJson.addProperty("enabled", element.isToggled());
            elementJson.addProperty("locked", element.isLocked());
            elementJson.addProperty("scale", element.getScale());

            // Save position
            JsonObject positionJson = new JsonObject();
            positionJson.addProperty("x", element.getPosition().x);
            positionJson.addProperty("y", element.getPosition().y);
            elementJson.add("position", positionJson);

            // Save all settings including sub-settings
            for (Setting<?> setting : element.getAllSettings()) {
                JsonObject settingJson = new JsonObject();
                saveSettingValue(settingJson, setting);
                settingsJson.add(setting.getName(), settingJson);
            }

            elementJson.add("settings", settingsJson);
            config.add(element.getName(), elementJson);
        }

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

        for (Element element : Leapfrog.ELEMENT) {
            if (!config.has(element.getName())) continue;

            JsonObject elementJson = config.getAsJsonObject(element.getName());

            // Load position
            if (elementJson.has("position")) {
                JsonObject positionJson = elementJson.getAsJsonObject("position");
                double x = positionJson.get("x").getAsDouble();
                double y = positionJson.get("y").getAsDouble();
                element.setPosition(new Vec2d(x, y));
            }

            // Load scale
            if (elementJson.has("scale")) {
                element.setScale(elementJson.get("scale").getAsFloat());
            }

            // Load locked state
            if (elementJson.has("locked")) {
                element.setLocked(elementJson.get("locked").getAsBoolean());
            }

            // Load settings
            if (elementJson.has("settings")) {
                JsonElement settingsElement = elementJson.get("settings");
                if (settingsElement.isJsonObject()) {
                    JsonObject settingsJson = settingsElement.getAsJsonObject();

                    // Load all settings including sub-settings
                    for (Setting<?> setting : element.getAllSettings()) {
                        if (settingsJson.has(setting.getName())) {
                            JsonElement settingElement = settingsJson.get(setting.getName());

                            // Check if this is old or new format
                            if (settingElement.isJsonObject()) {
                                // New format (JsonObject)
                                loadSettingValue(settingElement.getAsJsonObject(), setting);
                            } else {
                                // Old format (direct primitive value)
                                loadSettingValueLegacy(settingsJson, setting);
                            }
                        }
                    }
                }
            }

            // Load enabled state last
            if (elementJson.has("enabled")) {
                boolean shouldBeEnabled = elementJson.get("enabled").getAsBoolean();
                if (shouldBeEnabled != element.isToggled()) {
                    toggleElement(element, shouldBeEnabled);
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

    /**
     * Toggle an element to the specified state
     */
    private void toggleElement(Element element, boolean shouldBeEnabled) {
        try {
            if (element.isToggled() != shouldBeEnabled) {
                element.setToggled(shouldBeEnabled);
            }
        } catch (Exception ignored) {}
    }
}