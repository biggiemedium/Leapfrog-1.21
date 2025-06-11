package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.SettingHolder;

/**
 * Centralized settings for the HUD editor that manages background styles and other global HUD options.
 * This ensures settings are only initialized once regardless of how many HUD editor instances exist.
 *
 * @author PX
 * @created 2025-06-11
 */
public class HUDEditorSettings extends SettingHolder {

    /**
     * Global background settings for all elements
     */
    public final ModeSetting elementBackgroundType;
    public final NumberSetting elementBackgroundAlpha;
    public final NumberSetting elementBackgroundRadius;
    public final NumberSetting elementBlurStrength;
    public final NumberSetting elementOutlineWidth;

    /**
     * Global background settings for all text elements
     */
    public final ModeSetting textBackgroundType;
    public final NumberSetting textBackgroundAlpha;
    public final NumberSetting textBackgroundRadius;
    public final NumberSetting textBlurStrength;
    public final NumberSetting textOutlineWidth;

    public HUDEditorSettings() {
        super();

        this.elementBackgroundType = new ModeSetting("Element Background", this)
                .add(new SubMode("HUD Shader"), new SubMode("Blurry"), new SubMode("Outlined"), new SubMode("None"))
                .setDefault("HUD Shader");

        this.elementBackgroundAlpha = new NumberSetting("Element Alpha", this, 200, 1, 255, 0,
                () -> getCurrentElementBackgroundType() == Element.BackgroundType.NONE);

        this.elementBackgroundRadius = new NumberSetting("Element Radius", this, 2.0f, 0.0f, 10.0f, 1,
                () -> getCurrentElementBackgroundType() == Element.BackgroundType.NONE);

        this.elementBlurStrength = new NumberSetting("Element Blur Strength", this, 8.0f, 2.0f, 20.0f, 0,
                () -> getCurrentElementBackgroundType() != Element.BackgroundType.BLURRY);

        this.elementOutlineWidth = new NumberSetting("Element Outline Width", this, 1.5f, 0.5f, 2.0f, 1,
                () -> getCurrentElementBackgroundType() != Element.BackgroundType.OUTLINED);

        this.textBackgroundType = new ModeSetting("Text Background", this)
                .add(new SubMode("HUD Shader"), new SubMode("Blurry"), new SubMode("Outlined"), new SubMode("None"))
                .setDefault("None");

        this.textBackgroundAlpha = new NumberSetting("Text Alpha", this, 200, 1, 255, 0,
                () -> getCurrentTextBackgroundType() == Element.BackgroundType.NONE);

        this.textBackgroundRadius = new NumberSetting("Text Radius", this, 2.0f, 0.0f, 4.0f, 1,
                () -> getCurrentTextBackgroundType() == Element.BackgroundType.NONE);

        this.textBlurStrength = new NumberSetting("Text Blur Strength", this, 8.0f, 2.0f, 20.0f, 1,
                () -> getCurrentTextBackgroundType() != Element.BackgroundType.BLURRY);

        this.textOutlineWidth = new NumberSetting("Text Outline Width", this, 1.5f, 0.5f, 2.0f, 1,
                () -> getCurrentTextBackgroundType() != Element.BackgroundType.OUTLINED);
    }

    /**
     * Converts the current SubMode selection to a BackgroundType enum for element backgrounds
     */
    private Element.BackgroundType getCurrentElementBackgroundType() {
        if (elementBackgroundType.getValue() instanceof SubMode mode) {
            String name = mode.getName();
            return switch (name) {
                case "HUD Shader" -> Element.BackgroundType.HUD_SHADER;
                case "Blurry" -> Element.BackgroundType.BLURRY;
                case "Outlined" -> Element.BackgroundType.OUTLINED;
                case "None" -> Element.BackgroundType.NONE;
                default -> Element.BackgroundType.HUD_SHADER;
            };
        }
        return Element.BackgroundType.HUD_SHADER;
    }

    /**
     * Converts the current SubMode selection to a BackgroundType enum for text backgrounds
     */
    private Element.BackgroundType getCurrentTextBackgroundType() {
        if (textBackgroundType.getValue() instanceof SubMode mode) {
            String name = mode.getName();
            return switch (name) {
                case "HUD Shader" -> Element.BackgroundType.HUD_SHADER;
                case "Blurry" -> Element.BackgroundType.BLURRY;
                case "Outlined" -> Element.BackgroundType.OUTLINED;
                case "None" -> Element.BackgroundType.NONE;
                default -> Element.BackgroundType.NONE;
            };
        }
        return Element.BackgroundType.NONE;
    }

    /**
     * Updates the global background settings that elements will use.
     * This method should be called before rendering to ensure settings are synchronized.
     */
    public void updateGlobalBackgroundSettings() {
        Element.BackgroundType elementType = getCurrentElementBackgroundType();
        Element.BackgroundSettings elementSettings = new Element.BackgroundSettings(
                elementType != Element.BackgroundType.NONE,
                elementType,
                elementBackgroundAlpha.getValue().floatValue(),
                elementBackgroundRadius.getValue().floatValue(),
                elementBlurStrength.getValue().floatValue(),
                elementOutlineWidth.getValue().floatValue()
        );
        Element.BackgroundManager.setElementBackgroundSettings(elementSettings);

        Element.BackgroundType textType = getCurrentTextBackgroundType();
        Element.BackgroundSettings textSettings = new Element.BackgroundSettings(
                textType != Element.BackgroundType.NONE,
                textType,
                textBackgroundAlpha.getValue().floatValue(),
                textBackgroundRadius.getValue().floatValue(),
                textBlurStrength.getValue().floatValue(),
                textOutlineWidth.getValue().floatValue()
        );
        Element.BackgroundManager.setTextBackgroundSettings(textSettings);
    }
}