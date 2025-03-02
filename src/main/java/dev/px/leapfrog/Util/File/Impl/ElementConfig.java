package dev.px.leapfrog.Util.File.Impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Setting.Mode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.File.File;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

import java.awt.Color;

/**
 * @author biggiemedium
 * @created 2025-03-02 05:01:05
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

            // Save settings
            for (Setting setting : element.getSettings()) {
                saveSettingValue(settingsJson, setting);
            }

            elementJson.add("settings", settingsJson);
            config.add(element.getName(), elementJson);
        }

        write();
    }

    private void saveSettingValue(JsonObject settingsJson, Setting<?> setting) {
        String settingName = setting.getName();

        if (setting instanceof BooleanSetting) {
            settingsJson.addProperty(settingName, ((BooleanSetting) setting).getValue());
        }
        else if (setting instanceof NumberSetting) {
            settingsJson.addProperty(settingName, ((NumberSetting) setting).getValue());
        }
        else if (setting instanceof BoundNumberSetting) {
            BoundNumberSetting boundSetting = (BoundNumberSetting) setting;
            settingsJson.addProperty(settingName + "_first", boundSetting.getValue().doubleValue());
            settingsJson.addProperty(settingName + "_second", boundSetting.getSecondValue());
        }
        else if (setting instanceof BindSetting) {
            settingsJson.addProperty(settingName, ((BindSetting) setting).getValue().getBind());
        }
        else if (setting instanceof ColorSetting) {
            JsonObject colorJson = new JsonObject();
            Color color = ((ColorSetting) setting).getValue();
            colorJson.addProperty("red", color.getRed());
            colorJson.addProperty("green", color.getGreen());
            colorJson.addProperty("blue", color.getBlue());
            colorJson.addProperty("alpha", color.getAlpha());
            settingsJson.add(settingName + "_Color", colorJson);
        }
        else if (setting instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting) setting;
            if (modeSetting.getValue() != null) {
                settingsJson.addProperty(settingName, modeSetting.getValue().getName());
            }
        }
        else if (setting instanceof ListSetting && !(setting instanceof ModeSetting)) {
            ListSetting<?> listSetting = (ListSetting<?>) setting;
            if (listSetting.getValue() != null) {
                settingsJson.addProperty(settingName, listSetting.getValue().toString());
            }
        }
        else if (setting instanceof StringSetting) {
            String value = ((StringSetting) setting).getValue();
            value = value.replace("%", "<percentsign>");
            settingsJson.addProperty(settingName, value);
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
                loadElementSettings(element, elementJson.getAsJsonObject("settings"));
            }

            // Load enabled state last to ensure proper initialization
            if (elementJson.has("enabled")) {
                boolean shouldBeEnabled = elementJson.get("enabled").getAsBoolean();
                if (shouldBeEnabled != element.isToggled()) {
                    toggleElement(element, shouldBeEnabled);
                }
            }
        }
    }

    private void loadElementSettings(Element element, JsonObject settingsJson) {
        for (Setting setting : element.getSettings()) {
            try {
                loadSettingValue(settingsJson, setting);
            } catch (Exception ignored) {}
        }
    }

    private void loadSettingValue(JsonObject settingsJson, Setting<?> setting) {
        String settingName = setting.getName();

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
            try {
                int red = colorJson.get("red").getAsInt();
                int green = colorJson.get("green").getAsInt();
                int blue = colorJson.get("blue").getAsInt();
                int alpha = colorJson.get("alpha").getAsInt();
                ((ColorSetting) setting).setValue(new Color(red, green, blue, alpha));
            } catch (Exception ignored) {}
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
            loadListSetting(settingsJson, settingName, (ListSetting<?>) setting);
        }
        else if (setting instanceof StringSetting && settingsJson.has(settingName)) {
            String value = settingsJson.get(settingName).getAsString();
            value = value.replace("<percentsign>", "%");
            ((StringSetting) setting).setValue(value);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void loadListSetting(JsonObject settingsJson, String settingName, ListSetting<T> setting) {
        if (settingsJson.has(settingName)) {
            String valueName = settingsJson.get(settingName).getAsString();
            for (T mode : setting.getModes()) {
                if (mode.toString().equals(valueName)) {
                    setting.setValue(mode);
                    break;
                }
            }
        }
    }

    private void toggleElement(Element element, boolean shouldBeEnabled) {
        try {
            // First ensure the element is unregistered
            try {
                Leapfrog.EVENT_BUS.unregister(element);
            } catch (Exception ignored) {}

            // Set the toggle state
            element.setToggled(shouldBeEnabled);

            // Register if needed
            if (shouldBeEnabled) {
                try {
                    Leapfrog.EVENT_BUS.register(element);
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }
}