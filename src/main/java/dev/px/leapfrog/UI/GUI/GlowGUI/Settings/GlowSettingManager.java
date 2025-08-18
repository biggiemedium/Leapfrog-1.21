package dev.px.leapfrog.UI.GUI.GlowGUI.Settings;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.GUI.GlowGUI.Settings.GlowBooleanSettingRenderer;
import dev.px.leapfrog.UI.GUI.GlowGUI.Settings.GlowKeybindSettingRenderer;
import dev.px.leapfrog.UI.GUI.GlowGUI.Settings.GlowSettingRenderer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GlowSettingManager {

    private static final Map<Class<?>, GlowSettingRenderer<?>> renderers = new HashMap<>();

    static {
        // Register setting renderers
        renderers.put(BooleanSetting.class, new GlowBooleanSettingRenderer());
        renderers.put(BindSetting.class, new GlowKeybindSettingRenderer());
        // Add more renderers here as we create them
        // renderers.put(NumberSetting.class, new GlowNumberSettingRenderer());
    }

    /**
     * Get all settings that we can render (including hidden ones for animation)
     */
    public static List<Setting<?>> getAllSettings(Module module) {
        return module.getAllSettings().stream()
                .filter(setting -> renderers.containsKey(setting.getClass()))
                .toList();
    }

    /**
     * Get only currently visible settings (for logic purposes)
     */
    public static List<Setting<?>> getSupportedSettings(Module module) {
        return module.getAllSettings().stream()
                .filter(setting -> renderers.containsKey(setting.getClass()))
                .filter(setting -> {
                    // Check if setting should be visible
                    if (setting.getHideIf() == null) return true;
                    try {
                        // If hideIf returns true, the setting should be HIDDEN (so filter it out)
                        // If hideIf returns false, the setting should be VISIBLE (so keep it)
                        return !setting.getHideIf().getAsBoolean();
                    } catch (Exception e) {
                        System.err.println("Error evaluating hideIf for setting: " + setting.getName() + " - " + e.getMessage());
                        return true; // Default to visible if there's an error
                    }
                })
                .toList();
    }

    /**
     * Get visibility factor for a setting (for smooth animations)
     */
    public static float getSettingVisibility(Setting<?> setting, String modulePrefix) {
        GlowSettingRenderer<?> renderer = renderers.get(setting.getClass());
        if (renderer != null) {
            return renderer.getVisibility(setting, modulePrefix);
        }
        return 0f;
    }

    /**
     * Calculate the rendered height of a setting (accounting for visibility)
     */
    public static float getSettingRenderHeight(Setting<?> setting, String modulePrefix) {
        float visibility = getSettingVisibility(setting, modulePrefix);
        return GlowSettingRenderer.getSettingHeight() * visibility;
    }

    /**
     * Render a setting using its appropriate renderer
     */
    @SuppressWarnings("unchecked")
    public static void renderSetting(long vg, float x, float y, float width, Setting<?> setting,
                                     boolean isHovered, float alpha, String modulePrefix) {
        GlowSettingRenderer<Setting<?>> renderer =
                (GlowSettingRenderer<Setting<?>>) renderers.get(setting.getClass());

        if (renderer != null) {
            renderer.render(vg, x, y, width, setting, isHovered, alpha, modulePrefix);
        }
    }

    /**
     * Handle click on a setting using its appropriate renderer
     */
    @SuppressWarnings("unchecked")
    public static boolean handleSettingClick(Setting<?> setting, double mouseX, double mouseY,
                                             float x, float y, float width) {
        GlowSettingRenderer<Setting<?>> renderer =
                (GlowSettingRenderer<Setting<?>>) renderers.get(setting.getClass());

        if (renderer != null) {
            return renderer.handleClick(setting, mouseX, mouseY, x, y, width);
        }
        return false;
    }

    /**
     * Handle key press for a specific setting
     */
    @SuppressWarnings("unchecked")
    public static boolean handleKeyPress(Setting<?> setting, int keyCode, int scanCode, int modifiers) {
        GlowSettingRenderer<Setting<?>> renderer =
                (GlowSettingRenderer<Setting<?>>) renderers.get(setting.getClass());

        if (renderer != null) {
            return renderer.handleKeyPress(setting, keyCode, scanCode, modifiers);
        }
        return false;
    }

    /**
     * Handle key press for all settings in a module
     */
    public static boolean handleModuleKeyPress(Module module, int keyCode, int scanCode, int modifiers) {
        for (Setting<?> setting : getAllSettings(module)) { // Use all settings
            if (handleKeyPress(setting, keyCode, scanCode, modifiers)) {
                return true; // Key was consumed by a setting
            }
        }
        return false;
    }

    /**
     * Check if any setting is actively listening for input
     */
    @SuppressWarnings("unchecked")
    public static boolean hasActiveInput(Module module) {
        for (Setting<?> setting : getAllSettings(module)) { // Use all settings
            GlowSettingRenderer<Setting<?>> renderer =
                    (GlowSettingRenderer<Setting<?>>) renderers.get(setting.getClass());

            if (renderer != null && renderer.isListening(setting, module.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if any setting across all modules is listening for input
     */
    public static boolean hasAnyActiveInput(List<Module> modules) {
        for (Module module : modules) {
            if (hasActiveInput(module)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Calculate total height of all settings in a module
     */
    public static float calculateSettingsHeight(Module module, float settingSpacing) {
        List<Setting<?>> settings = getAllSettings(module); // Use all settings for height calculation

        float totalHeight = settingSpacing;
        for (Setting<?> setting : settings) {
            float visibility = getSettingVisibility(setting, module.getName());
            totalHeight += (GlowSettingRenderer.getSettingHeight() + settingSpacing) * visibility;
        }
        return totalHeight;
    }

    /**
     * Check if module has any supported settings
     */
    public static boolean hasSettings(Module module) {
        return !getAllSettings(module).isEmpty();
    }

    /**
     * Stop all keybind listening states
     */
    public static void stopAllListening() {
        GlowKeybindSettingRenderer.stopAllListening();
    }
}