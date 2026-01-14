package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

/**
 * Toggle button for boolean settings
 */
public class DropdownBooleanButton extends DropdownSettingButton<Boolean> {

    private Animation toggleAnimation;
    private Animation hoverAnimation;
    private static final float TOGGLE_WIDTH = 20f;
    private static final float TOGGLE_HEIGHT = 8f;
    private static final float TOGGLE_RADIUS = 4f;
    private static final float KNOB_RADIUS = 5f;

    /**
     * Creates a new boolean toggle button
     *
     * @param position Position vector
     * @param size Size vector
     * @param setting Boolean setting to control
     */
    public DropdownBooleanButton(Vec2d position, Vec2d size, BooleanSetting setting) {
        super(position, size, setting);
        this.toggleAnimation = new Animation(200, setting.getValue(), Easing.CUBIC_OUT);
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        toggleAnimation.setState(setting.getValue());
        hoverAnimation.setState(hovered);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;

        // Center the toggle button vertically
        float toggleX = x + width - TOGGLE_WIDTH - NAME_PADDING - 2;
        float toggleY = y + (SETTING_HEIGHT - TOGGLE_HEIGHT) / 2;

        // Calculate maximum name width
        float nameMaxWidth = width - TOGGLE_WIDTH - (NAME_PADDING * 3);
        String settingName = truncateName(vg, setting.getName(), nameMaxWidth);

        // Render the setting name
        float nameY = y + SETTING_HEIGHT/2;
        renderSettingName(vg, settingName, x + NAME_PADDING, nameY);

        // Draw the toggle track background with subtle depth effect
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, toggleX, toggleY, TOGGLE_WIDTH, TOGGLE_HEIGHT, TOGGLE_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            // Shadow effect on the track
            NVGColor shadowColor = NVGColor.calloc(stack);
            shadowColor.r(0.1f);
            shadowColor.g(0.1f);
            shadowColor.b(0.1f);
            shadowColor.a(0.3f);

            NanoVG.nvgFillColor(vg, shadowColor);
            NanoVGRenderer.fill(vg);
        }

        // Draw the actual toggle track with gradient.json
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, toggleX + 0.5f, toggleY + 0.5f,
                TOGGLE_WIDTH - 1f, TOGGLE_HEIGHT - 1f, TOGGLE_RADIUS - 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            // Apply animated gradient.json based on toggle state
            float progress = (float) toggleAnimation.getAnimationFactor();
            float hoverProgress = (float) hoverAnimation.getAnimationFactor() * 0.15f;

            if (progress > 0.01f) {
                // ON state - with animated gradient.json
                NVGColor startColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 180 + (int)(hoverProgress * 75)), stack);
                NVGColor endColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(60, 200 + (int)(hoverProgress * 55)), stack);

                NVGPaint paint = NVGPaint.calloc(stack);
                NanoVG.nvgLinearGradient(vg, toggleX, toggleY, toggleX + TOGGLE_WIDTH, toggleY,
                        startColor, endColor, paint);
                NanoVG.nvgFillPaint(vg, paint);
            } else {
                // OFF state - with subtle gradient.json
                NVGColor trackColor = NVGColor.calloc(stack);
                trackColor.r(0.22f + hoverProgress);
                trackColor.g(0.22f + hoverProgress);
                trackColor.b(0.24f + hoverProgress);
                trackColor.a(0.9f);

                NanoVG.nvgFillColor(vg, trackColor);
            }
        }

        NanoVGRenderer.fill(vg);

        // Draw the toggle knob with shadow and highlight
        float progress = (float) toggleAnimation.getAnimationFactor();
        float knobX = toggleX + (progress * (TOGGLE_WIDTH - 2*KNOB_RADIUS)) + KNOB_RADIUS;
        float knobY = toggleY + TOGGLE_HEIGHT/2;

        // Draw knob shadow
        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, knobX + 0.5f, knobY + 0.5f, KNOB_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowColor = NVGColor.calloc(stack);
            shadowColor.r(0.1f);
            shadowColor.g(0.1f);
            shadowColor.b(0.1f);
            shadowColor.a(0.2f);

            NanoVG.nvgFillColor(vg, shadowColor);
        }

        NanoVGRenderer.fill(vg);

        // Draw the knob with gradient.json
        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, knobX, knobY, KNOB_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            float hoverProgress = (float) hoverAnimation.getAnimationFactor() * 0.1f;

            // Create gradient.json for knob
            NVGColor topColor = NVGColor.calloc(stack);
            topColor.r(1.0f);
            topColor.g(1.0f);
            topColor.b(1.0f);
            topColor.a(0.95f + hoverProgress);

            NVGColor bottomColor = NVGColor.calloc(stack);
            bottomColor.r(0.92f + hoverProgress);
            bottomColor.g(0.92f + hoverProgress);
            bottomColor.b(0.94f + hoverProgress);
            bottomColor.a(0.95f);

            NVGPaint paint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, knobX, knobY - KNOB_RADIUS, knobX, knobY + KNOB_RADIUS,
                    topColor, bottomColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);

        // Add subtle highlight to knob when enabled
        if (setting.getValue()) {
            NanoVGRenderer.beginPath(vg);
            NanoVG.nvgCircle(vg, knobX, knobY, KNOB_RADIUS * 0.6f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor glowColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(30, 30), stack);
                NanoVG.nvgFillColor(vg, glowColor);
            }

            NanoVGRenderer.fill(vg);
        }
    }

    /**
     * Truncates name if it's too long to fit in available space
     *
     * @param vg NanoVG context
     * @param name Text to truncate
     * @param maxWidth Maximum width available
     * @return Truncated text with ellipsis if needed
     */
    private String truncateName(long vg, String name, float maxWidth) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);
        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, name);
        float textWidth = bounds[2] - bounds[0];

        if (textWidth <= maxWidth) {
            return name;
        }

        int charCount = name.length();
        while (charCount > 0) {
            String trimmed = name.substring(0, charCount) + "...";
            float[] trimmedBounds = NanoVGRenderer.textBounds(vg, 0, 0, trimmed);
            float trimmedWidth = trimmedBounds[2] - trimmedBounds[0];

            if (trimmedWidth <= maxWidth) {
                return trimmed;
            }
            charCount--;
        }

        return "...";
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered) {
            setting.setValue(!setting.getValue());
            toggleAnimation.setState(setting.getValue());
        }
    }
}