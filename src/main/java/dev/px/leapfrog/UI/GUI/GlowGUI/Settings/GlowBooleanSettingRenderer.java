package dev.px.leapfrog.UI.GUI.GlowGUI.Settings;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public class GlowBooleanSettingRenderer extends GlowSettingRenderer<BooleanSetting> {

    @Override
    public void render(long vg, float x, float y, float width, BooleanSetting setting,
                       boolean isHovered, float alpha, String modulePrefix) {

        renderWithAnimations(vg, x, y, width, setting, modulePrefix, () -> {
            boolean isActive = setting.getValue();

            // Background
            renderSettingBackground(vg, x, y, width, isActive, isHovered, alpha);

            // Left accent
            renderLeftAccent(vg, x, y, isActive, alpha);

            // Setting name
            renderSettingName(vg, x, y, setting.getName(), isActive, isHovered, alpha, width - 40);

            // Toggle switch
            renderToggleSwitch(vg, x + width - 20, y + SETTING_HEIGHT * 0.5f, isActive, isHovered, alpha);

            // Border
            renderSettingBorder(vg, x, y, width, isActive, isHovered, alpha);
        });
    }

    @Override
    public boolean handleClick(BooleanSetting setting, double mouseX, double mouseY,
                               float x, float y, float width) {
        // Click anywhere on the setting to toggle
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + SETTING_HEIGHT) {
            setting.setValue(!setting.getValue());
            return true;
        }
        return false;
    }

    private void renderToggleSwitch(long vg, float centerX, float centerY,
                                    boolean enabled, boolean hovered, float alpha) {
        float toggleWidth = 16f;
        float toggleHeight = 8f;
        float knobRadius = 3f;

        // Toggle track
        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRoundedRect(vg, centerX - toggleWidth * 0.5f, centerY - toggleHeight * 0.5f,
                toggleWidth, toggleHeight, toggleHeight * 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            if (enabled) {
                NVGColor startColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(120, 255), (int)(200 * alpha)), stack);
                NVGColor endColor = ColorUtil.getNVGColor(
                        ColorUtil.applyOpacity(ColorUtil.getClientColor(140, 255), (int)(160 * alpha)), stack);

                NVGPaint trackPaint = NVGPaint.calloc(stack);
                NanoVG.nvgLinearGradient(vg, centerX - toggleWidth * 0.5f, centerY - toggleHeight * 0.5f,
                        centerX + toggleWidth * 0.5f, centerY + toggleHeight * 0.5f,
                        startColor, endColor, trackPaint);
                NanoVG.nvgFillPaint(vg, trackPaint);
            } else {
                NVGColor trackColor = NVGColor.calloc(stack);
                float intensity = hovered ? 0.3f : 0.25f;
                trackColor.r(intensity); trackColor.g(intensity); trackColor.b(intensity);
                trackColor.a(0.8f * alpha);
                NanoVG.nvgFillColor(vg, trackColor);
            }
        }

        NanoVG.nvgFill(vg);

        // Toggle knob
        float knobX = centerX + (enabled ? toggleWidth * 0.25f : -toggleWidth * 0.25f);

        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgCircle(vg, knobX, centerY, knobRadius);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor knobColor = NVGColor.calloc(stack);
            knobColor.r(0.95f); knobColor.g(0.95f); knobColor.b(0.95f);
            knobColor.a(0.9f * alpha);
            NanoVG.nvgFillColor(vg, knobColor);
        }

        NanoVG.nvgFill(vg);
    }
}