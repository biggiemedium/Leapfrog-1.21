package dev.px.leapfrog.UI.GUI.GlowGUI.Settings;

import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.util.HashMap;
import java.util.Map;

public abstract class GlowSettingRenderer<T extends Setting<?>> {

    protected static final float SETTING_HEIGHT = 28.0f;
    private static final Map<String, Animation> visibilityAnimations = new HashMap<>();
    private static final Map<String, Animation> slideAnimations = new HashMap<>();

    /**
     * Render the setting with alpha and slide animation for smooth visibility
     */
    public abstract void render(long vg, float x, float y, float width, T setting,
                                boolean isHovered, float alpha, String modulePrefix);

    /**
     * Handle clicks on this setting type
     */
    public abstract boolean handleClick(T setting, double mouseX, double mouseY,
                                        float x, float y, float width);

    /**
     * Handle key press events (override if needed)
     */
    public boolean handleKeyPress(T setting, int keyCode, int scanCode, int modifiers) {
        return false;
    }

    /**
     * Check if this setting type is actively listening for input
     */
    public boolean isListening(T setting, String modulePrefix) {
        return false;
    }

    /**
     * Get the visibility factor for smooth show/hide animations
     */
    protected float getVisibility(Setting<?> setting, String modulePrefix) {
        String settingKey = modulePrefix + "." + setting.getName();

        // Check if setting should be visible based on hideIf condition
        boolean shouldBeVisible = true;
        if (setting.getHideIf() != null) {
            try {
                boolean hideIfResult = setting.getHideIf().getAsBoolean();
                shouldBeVisible = !hideIfResult;
            } catch (Exception e) {
                shouldBeVisible = true;
                System.err.println("Error evaluating hideIf for setting: " + setting.getName() + " - " + e.getMessage());
            }
        }

        // Create animation with initialState = true (so it starts visible and can animate to hidden)
        Animation visibilityAnim = visibilityAnimations.computeIfAbsent(settingKey,
                k -> new Animation(300, true, Easing.EXPO_OUT));

        // Get current state before setting new state
        boolean currentState = visibilityAnim.getState();

        // Only update state if it actually changed (prevents unnecessary resets)
        if (currentState != shouldBeVisible) {
            visibilityAnim.setState(shouldBeVisible);
        }

        float visibility = (float) visibilityAnim.getAnimationFactor();

        // Debug output
        if (setting.getName().contains("Setting B") || setting.getName().contains("Setting C")) {
            System.out.println("Setting: " + setting.getName() +
                    " | shouldBeVisible: " + shouldBeVisible +
                    " | currentState: " + currentState +
                    " | newState: " + visibilityAnim.getState() +
                    " | animationFactor: " + visibility);
        }

        return visibility;
    }

    /**
     * Get slide animation for smooth appearance
     */
    protected float getSlideAnimation(Setting<?> setting, String modulePrefix) {
        String settingKey = modulePrefix + "." + setting.getName() + ".slide";

        // Check if setting should be visible based on hideIf condition
        boolean shouldBeVisible = true;
        if (setting.getHideIf() != null) {
            try {
                boolean hideIfResult = setting.getHideIf().getAsBoolean();
                shouldBeVisible = !hideIfResult;
            } catch (Exception e) {
                shouldBeVisible = true;
                System.err.println("Error evaluating hideIf for setting: " + setting.getName() + " - " + e.getMessage());
            }
        }

        // Create animation with initialState = true (so it starts visible and can animate to hidden)
        Animation slideAnim = slideAnimations.computeIfAbsent(settingKey,
                k -> new Animation(350, true, Easing.EXPO_OUT));

        // Only update state if it actually changed
        if (slideAnim.getState() != shouldBeVisible) {
            slideAnim.setState(shouldBeVisible);
        }

        return (float) slideAnim.getAnimationFactor();
    }

    /**
     * Render setting with slide and fade animations
     */
    protected void renderWithAnimations(long vg, float x, float y, float width, Setting<?> setting,
                                        String modulePrefix, Runnable renderContent) {
        float visibility = getVisibility(setting, modulePrefix);
        float slideProgress = getSlideAnimation(setting, modulePrefix);

        // Early exit if setting is completely invisible
        if (visibility < 0.01f) return;

        // Apply slide animation (slide from left)
        float slideOffset = (1.0f - slideProgress) * -20f;

        NanoVG.nvgSave(vg);
        NanoVG.nvgTranslate(vg, slideOffset, 0);

        // Apply fade animation
        NanoVG.nvgGlobalAlpha(vg, visibility);

        renderContent.run();

        NanoVG.nvgRestore(vg);
    }

    /**
     * Render common setting background
     */
    protected void renderSettingBackground(long vg, float x, float y, float width,
                                           boolean isActive, boolean isHovered, float alpha) {
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, x, y, width, SETTING_HEIGHT, 3f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            if (isActive) {
                float intensity = isHovered ? 0.07f : 0.055f;
                bgColor.r(intensity);
                bgColor.g(intensity + 0.008f);
                bgColor.b(intensity + 0.015f);
            } else {
                float intensity = isHovered ? 0.06f : 0.045f;
                bgColor.r(intensity);
                bgColor.g(intensity);
                bgColor.b(intensity);
            }
            bgColor.a(0.9f * alpha);
            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVG.nvgFill(vg);
    }

    /**
     * Render left accent for active settings
     */
    protected void renderLeftAccent(long vg, float x, float y, boolean isActive, float alpha) {
        if (isActive) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRectVarying(vg, x, y, 2, SETTING_HEIGHT, 3f, 0, 0, 3f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor accentColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(120, 255), (int)(120 * alpha)), stack);
                NanoVG.nvgFillColor(vg, accentColor);
            }

            NanoVG.nvgFill(vg);
        }
    }

    /**
     * Render setting name with proper styling
     */
    protected void renderSettingName(long vg, float x, float y, String name,
                                     boolean isActive, boolean isHovered, float alpha, float maxWidth) {
        NanoVG.nvgFontFace(vg, isActive ? "regular_bold" : "default");
        NanoVG.nvgFontSize(vg, 10);
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            if (isActive) {
                textColor.r(0.9f); textColor.g(0.9f); textColor.b(0.9f);
            } else {
                float intensity = isHovered ? 0.8f : 0.7f;
                textColor.r(intensity); textColor.g(intensity); textColor.b(intensity);
            }
            textColor.a(0.95f * alpha);
            NanoVG.nvgFillColor(vg, textColor);
        }

        String displayName = truncateText(vg, name, maxWidth);
        NanoVG.nvgText(vg, x + (isActive ? 10 : 8), y + SETTING_HEIGHT * 0.5f, displayName);
    }

    /**
     * Render setting border
     */
    protected void renderSettingBorder(long vg, float x, float y, float width,
                                       boolean isActive, boolean isHovered, float alpha) {
        if (isHovered || isActive) {
            NanoVG.nvgBeginPath(vg);
            NanoVG.nvgRoundedRect(vg, x, y, width, SETTING_HEIGHT, 3f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor borderColor;
                if (isActive) {
                    borderColor = ColorUtil.getNVGColor(
                            ColorUtil.applyOpacity(ColorUtil.getClientColor(120, 255), (int)(60 * alpha)), stack);
                } else {
                    borderColor = ColorUtil.getNVGColor(
                            ColorUtil.applyOpacity(ColorUtil.getClientColor(180, 255), (int)(40 * alpha)), stack);
                }
                NanoVG.nvgStrokeWidth(vg, 0.5f);
                NanoVG.nvgStrokeColor(vg, borderColor);
            }

            NanoVG.nvgStroke(vg);
        }
    }

    /**
     * Utility method to truncate text
     */
    protected String truncateText(long vg, String text, float maxWidth) {
        float[] bounds = new float[4];
        NanoVG.nvgTextBounds(vg, 0, 0, text, bounds);
        if (bounds[2] - bounds[0] <= maxWidth) return text;

        int charCount = text.length();
        while (charCount > 0) {
            String trimmed = text.substring(0, charCount) + "...";
            NanoVG.nvgTextBounds(vg, 0, 0, trimmed, bounds);
            if (bounds[2] - bounds[0] <= maxWidth) return trimmed;
            charCount--;
        }
        return "...";
    }

    public static float getSettingHeight() {
        return SETTING_HEIGHT;
    }
}