package dev.px.leapfrog.Util.File.Impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Util.File.File;

import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;

public class ModuleConfig extends File {

    public ModuleConfig(String configName) {
        super("Modules", "Configs/" + configName + "/SettingHolder");
    }

    @Override
    public void save() {
        JsonObject modulesJson = new JsonObject();

        for(Module m : Leapfrog.MODULE) {
            JsonObject moduleJson = new JsonObject();
            JsonObject settingsJson = new JsonObject();

            moduleJson.addProperty("enabled", m.isToggled());
            moduleJson.addProperty("visible", m.isDrawn());

            for(Setting s : m.getSettings()) {
                String settingName = s.getName();
                Object value = s.getValue();

                if(value instanceof BooleanSetting) {
                    settingsJson.addProperty(settingName, (Boolean) s.getValue());
                } else if(value instanceof NumberSetting) {
                    settingsJson.addProperty(settingName, (Number) s.getValue());
                } else if(value instanceof BoundNumberSetting) {
                    settingsJson.addProperty(settingName + "_first", ((BoundNumberSetting) value).getValue().doubleValue());
                    settingsJson.addProperty(settingName + "_second", ((BoundNumberSetting) s.getValue()).getSecondValue());
                } else if (value instanceof BindSetting) {
                    settingsJson.addProperty(settingName, ((BindSetting) value).getValue().getBind());
                } else if (value instanceof ColorSetting) {
                    JsonObject color = new JsonObject();
                    color.addProperty(settingName + " red", ((ColorSetting) value).getValue().getRed());
                    color.addProperty(settingName + " green", ((ColorSetting) value).getValue().getGreen());
                    color.addProperty(settingName + " blue", ((ColorSetting) value).getValue().getBlue());
                    color.addProperty(settingName + " alpha", ((ColorSetting) value).getValue().getAlpha());
                    settingsJson.add(settingName + "_Color", color);
                } else if (value instanceof ListSetting<?>) {
                    final ListSetting<?> enumValue = (ListSetting<?>) value;
                    settingsJson.addProperty(settingName + "_value", enumValue.getValue().toString());
                }
            }
            moduleJson.add("settings", settingsJson);
            modulesJson.add(m.getName(), moduleJson);

        }

        try {
            String json = getGSON().toJson(modulesJson);
            Files.write(getPath(), json.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            System.out.println("Successfully saved module configuration to: " + getPath());
        } catch (IOException e) {
            System.err.println("Error saving module configuration: " + e.getMessage());
            e.printStackTrace();
        }

    }

    @Override
    public void load() {
        try {
            if (!Files.exists(getPath())) {
                System.out.println("Module config file does not exist: " + getPath());
                // Create default config
                save();
                return;
            }

            String json = new String(Files.readAllBytes(getPath()), StandardCharsets.UTF_8);
            JsonObject modulesJson = JsonParser.parseString(json).getAsJsonObject();

            Map<String, Module> moduleMap = new HashMap<>();
            for (Module module : Leapfrog.MODULE) {
                moduleMap.put(module.getName(), module);
            }

            for (Map.Entry<String, JsonElement> entry : modulesJson.entrySet()) {
                String moduleName = entry.getKey();
                Module module = moduleMap.get(moduleName);

                if (module != null) {
                    JsonObject moduleJson = entry.getValue().getAsJsonObject();

                    if (moduleJson.has("enabled")) {
                        boolean enabled = moduleJson.get("enabled").getAsBoolean();
                        module.setToggled(enabled);
                    }

                    if (moduleJson.has("visible")) {
                        boolean visible = moduleJson.get("visible").getAsBoolean();
                        module.setDrawn(visible);
                    }

                    if (moduleJson.has("settings")) {
                        JsonObject settingsJson = moduleJson.getAsJsonObject("settings");

                        Map<String, Setting> settingMap = new HashMap<>();
                        for (Setting setting : module.getSettings()) {
                            settingMap.put(setting.getName(), setting);
                        }

                        for (Map.Entry<String, JsonElement> settingEntry : settingsJson.entrySet()) {
                            String settingName = settingEntry.getKey();
                            Setting setting = settingMap.get(settingName);

                            if (settingName.contains("_Color") || settingName.contains("_first") ||
                                    settingName.contains("_second")) {
                                continue;
                            }

                            if (setting != null) {
                                Object settingValue = setting.getValue();

                                if (settingValue instanceof BooleanSetting) {
                                    ((BooleanSetting) settingValue).setValue(settingsJson.get(settingName).getAsBoolean());
                                } else if (settingValue instanceof NumberSetting) {
                                    ((NumberSetting) settingValue).setValue(settingsJson.get(settingName).getAsDouble());
                                } else if (settingValue instanceof BoundNumberSetting) {
                                    if (settingsJson.has(settingName + "_first") && settingsJson.has(settingName + "_second")) {
                                        double first = settingsJson.get(settingName + "_first").getAsDouble();
                                        double second = settingsJson.get(settingName + "_second").getAsDouble();
                                        ((BoundNumberSetting) settingValue).setValue(first);
                                        ((BoundNumberSetting) settingValue).setSecondValue(second);
                                    }
                                } else if (settingValue instanceof BindSetting) {
                                    int keyBind = settingsJson.get(settingName).getAsInt();
                                    ((BindSetting) settingValue).getValue().setBind(keyBind);
                                } else if (settingValue instanceof ColorSetting) {
                                    if (settingsJson.has(settingName + "_Color")) {
                                        JsonObject colorJson = settingsJson.getAsJsonObject(settingName + "_Color");
                                        int red = colorJson.get("red").getAsInt();
                                        int green = colorJson.get("green").getAsInt();
                                        int blue = colorJson.get("blue").getAsInt();
                                        int alpha = colorJson.get("alpha").getAsInt();

                                        Color color = new Color(red, green, blue, alpha);
                                        ((ColorSetting) settingValue).setValue(color);
                                    }
                                } else if (settingValue instanceof ListSetting<?>) {
                                    @SuppressWarnings("unchecked")
                                    ListSetting<Enum<?>> listSetting = (ListSetting<Enum<?>>) settingValue;
                                    String valueName = settingsJson.get(settingName).getAsString();

                                    for (Enum<?> enumValue : listSetting.getModes()) {
                                        if (enumValue.name().equals(valueName)) {
                                            listSetting.setValue(enumValue);
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            System.out.println("Successfully loaded module configuration from: " + getPath());
        } catch (IOException e) {
            System.err.println("Error loading module configuration: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error while loading module configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
