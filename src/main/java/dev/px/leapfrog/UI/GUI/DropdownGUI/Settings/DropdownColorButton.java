package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Util.Math.MathUtil;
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

import java.awt.Color;

/**
 * Color picker implementation for dropdown settings
 */
public class DropdownColorButton extends DropdownSettingButton<Color> {

    private boolean expanded;
    private Animation hoverAnimation;
    private Animation expandAnimation;

    private static final float COLOR_SWATCH_SIZE = 12f;
    private static final float COLOR_PICKER_HEIGHT = 126f;
    private static final float CORNER_RADIUS = 3.0f;
    private static final float SB_PICKER_SIZE = 82f;
    private static final float SLIDER_HEIGHT = 8f;
    private static final float COLOR_PRESET_SIZE = 12f;
    private static final float SPACING = 6f;

    /**
     * Drag state: -1=none, 0=hue slider, 1=saturation/brightness picker, 2=alpha slider
     */
    private int dragComponent = -1;

    private float hue = 0f;
    private float saturation = 1f;
    private float brightness = 1f;
    private float alpha = 1f;

    private final Color[] presetColors = {
            Color.WHITE,
            new Color(210, 210, 210),
            new Color(120, 120, 120),
            Color.BLACK,
            new Color(255, 50, 50),
            new Color(50, 220, 50),
            new Color(50, 150, 255),
            new Color(255, 220, 0),
            new Color(255, 150, 0),
            new Color(230, 0, 230),
            new Color(0, 200, 200),
            new Color(150, 100, 255)
    };

    private int hoveredPreset = -1;

    public DropdownColorButton(Vec2d position, Vec2d size, ColorSetting setting) {
        super(position, size, setting);
        this.expanded = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);
        this.expandAnimation = new Animation(180, false, Easing.CUBIC_IN_OUT);
        updateFromColor(setting.getValue());
    }

    /**
     * Updates the HSB values from the current color value
     */
    private void updateFromColor(Color color) {
        if (dragComponent == -1) {
            float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
            this.hue = hsb[0];
            this.saturation = hsb[1];
            this.brightness = hsb[2];
            this.alpha = color.getAlpha() / 255f;
        }
    }

    /**
     * Gets the current color based on HSB values
     */
    private Color getCurrentColor() {
        Color rgb = Color.getHSBColor(hue, saturation, brightness);
        return new Color(rgb.getRed(), rgb.getGreen(), rgb.getBlue(), (int)(alpha * 255));
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        updateFromColor(setting.getValue());
        hoverAnimation.setState(hovered);
        expandAnimation.setState(expanded);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float expandProgress = (float) expandAnimation.getAnimationFactor();

        float swatchX = x + width - COLOR_SWATCH_SIZE - NAME_PADDING;
        float swatchY = y + (SETTING_HEIGHT - COLOR_SWATCH_SIZE) / 2;

        float nameMaxWidth = width - COLOR_SWATCH_SIZE - (NAME_PADDING * 3);
        String name = truncateText(vg, setting.getName(), nameMaxWidth);
        renderSettingName(vg, name, x + NAME_PADDING, y + SETTING_HEIGHT/2);

        renderColorSwatch(vg, swatchX, swatchY, setting.getValue());

        if (expandProgress > 0.01f) {
            renderExpandedPicker(vg, x, y + SETTING_HEIGHT, width,
                    COLOR_PICKER_HEIGHT * expandProgress, mouseX, mouseY);
        }
    }

    /**
     * Renders the color swatch on main button
     */
    private void renderColorSwatch(long vg, float x, float y, Color color) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x - 1, y - 1,
                COLOR_SWATCH_SIZE + 2, COLOR_SWATCH_SIZE + 2, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = NVGColor.calloc(stack);
            borderColor.r(0.3f);
            borderColor.g(0.3f);
            borderColor.b(0.3f);
            borderColor.a(0.8f);
            NanoVG.nvgFillColor(vg, borderColor);
        }

        NanoVGRenderer.fill(vg);

        if (color.getAlpha() < 255) {
            renderCheckerboard(vg, x, y, COLOR_SWATCH_SIZE, COLOR_SWATCH_SIZE, 3);
        }

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, COLOR_SWATCH_SIZE, COLOR_SWATCH_SIZE, CORNER_RADIUS - 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f);
            NanoVG.nvgFillColor(vg, nvgColor);
        }

        NanoVGRenderer.fill(vg);
    }

    /**
     * Renders the expanded color picker interface
     */
    private void renderExpandedPicker(long vg, float x, float y, float width, float height, int mouseX, int mouseY) {
        NanoVG.nvgSave(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.16f);
            bgColor.g(0.16f);
            bgColor.b(0.17f);
            bgColor.a(0.95f);
            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        if (height < 20) {
            NanoVG.nvgRestore(vg);
            return;
        }

        float fadeIn = Math.min(1.0f, height / 70f);

        NanoVG.nvgIntersectScissor(vg, x, y, width, height);

        float pickerSize = Math.min(SB_PICKER_SIZE, width - 20);
        float centerX = x + width / 2;
        float pickerX = centerX - pickerSize / 2;
        float pickerY = y + SPACING;

        renderSaturationBrightnessPicker(vg, pickerX, pickerY, pickerSize, fadeIn);

        float sliderY = pickerY + pickerSize + SPACING;
        float sliderWidth = pickerSize;
        float sliderX = pickerX;

        renderHueSlider(vg, sliderX, sliderY, sliderWidth, SLIDER_HEIGHT, fadeIn);
        renderAlphaSlider(vg, sliderX, sliderY + SLIDER_HEIGHT + SPACING, sliderWidth, SLIDER_HEIGHT, fadeIn);

        renderPresetColors(vg, x, sliderY + (SLIDER_HEIGHT + SPACING) * 2 + SPACING,
                width, COLOR_PRESET_SIZE, fadeIn, mouseX, mouseY);

        NanoVG.nvgRestore(vg);
    }

    /**
     * Renders the saturation/brightness picker area
     */
    private void renderSaturationBrightnessPicker(long vg, float x, float y, float size, float opacity) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, size, size, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            Color baseColor = Color.getHSBColor(hue, 1.0f, 1.0f);

            NVGPaint paint = NVGPaint.calloc(stack);
            NVGColor color1 = NVGColor.calloc(stack);
            NVGColor color2 = NVGColor.calloc(stack);

            color1.r(baseColor.getRed() / 255f);
            color1.g(baseColor.getGreen() / 255f);
            color1.b(baseColor.getBlue() / 255f);
            color1.a(opacity);

            color2.r(1.0f);
            color2.g(1.0f);
            color2.b(1.0f);
            color2.a(0.0f);

            NanoVG.nvgLinearGradient(vg, x, y, x + size, y, color1, color2, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, size, size, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGPaint paint = NVGPaint.calloc(stack);
            NVGColor color1 = NVGColor.calloc(stack);
            NVGColor color2 = NVGColor.calloc(stack);

            color1.r(0.0f);
            color1.g(0.0f);
            color1.b(0.0f);
            color1.a(0.0f);

            color2.r(0.0f);
            color2.g(0.0f);
            color2.b(0.0f);
            color2.a(opacity);

            NanoVG.nvgLinearGradient(vg, x, y, x, y + size, color1, color2, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);

        float knobX = x + saturation * size;
        float knobY = y + (1.0f - brightness) * size;

        renderKnob(vg, knobX, knobY, 5f, opacity, getCurrentColor());
    }

    /**
     * Renders the hue slider
     */
    private void renderHueSlider(long vg, float x, float y, float width, float height, float opacity) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, height / 2);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.1f);
            bgColor.g(0.1f);
            bgColor.b(0.1f);
            bgColor.a(0.5f * opacity);
            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVG.nvgSave(vg);
        NanoVG.nvgIntersectScissor(vg, x, y, width, height);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            int segments = 36;
            float segmentWidth = width / segments;

            for (int i = 0; i < segments; i++) {
                float hueValue = i / (float)segments;
                float segX = x + i * segmentWidth;

                Color color = Color.getHSBColor(hueValue, 1.0f, 1.0f);

                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.rect(vg, segX, y, segmentWidth + 1, height);

                NVGColor nvgColor = NVGColor.calloc(stack);
                nvgColor.r(color.getRed() / 255f);
                nvgColor.g(color.getGreen() / 255f);
                nvgColor.b(color.getBlue() / 255f);
                nvgColor.a(opacity);

                NanoVG.nvgFillColor(vg, nvgColor);
                NanoVGRenderer.fill(vg);
            }
        }

        NanoVG.nvgRestore(vg);

        float knobX = x + hue * width;
        float knobY = y + height / 2;

        Color hueColor = Color.getHSBColor(hue, 1.0f, 1.0f);
        renderKnob(vg, knobX, knobY, height * 0.8f, opacity, hueColor);
    }

    /**
     * Renders the alpha slider
     */
    private void renderAlphaSlider(long vg, float x, float y, float width, float height, float opacity) {
        renderCheckerboard(vg, x, y, width, height, 4);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, height / 2);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            Color baseColor = Color.getHSBColor(hue, saturation, brightness);

            NVGPaint paint = NVGPaint.calloc(stack);
            NVGColor color1 = NVGColor.calloc(stack);
            NVGColor color2 = NVGColor.calloc(stack);

            color1.r(baseColor.getRed() / 255f);
            color1.g(baseColor.getGreen() / 255f);
            color1.b(baseColor.getBlue() / 255f);
            color1.a(0.0f);

            color2.r(baseColor.getRed() / 255f);
            color2.g(baseColor.getGreen() / 255f);
            color2.b(baseColor.getBlue() / 255f);
            color2.a(opacity);

            NanoVG.nvgLinearGradient(vg, x, y, x + width, y, color1, color2, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);

        float knobX = x + alpha * width;
        float knobY = y + height / 2;

        renderKnob(vg, knobX, knobY, height * 0.8f, opacity, getCurrentColor());
    }

    /**
     * Renders a slider/picker knob
     */
    private void renderKnob(long vg, float x, float y, float radius, float opacity, Color color) {
        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, x, y, radius + 1);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = NVGColor.calloc(stack);
            borderColor.r(0.1f);
            borderColor.g(0.1f);
            borderColor.b(0.1f);
            borderColor.a(0.3f * opacity);
            NanoVG.nvgFillColor(vg, borderColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, x, y, radius);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor knobColor = NVGColor.calloc(stack);
            knobColor.r(0.9f);
            knobColor.g(0.9f);
            knobColor.b(0.9f);
            knobColor.a(opacity);
            NanoVG.nvgFillColor(vg, knobColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, x, y, radius - 1.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor innerColor = NVGColor.calloc(stack);
            innerColor.r(color.getRed() / 255f);
            innerColor.g(color.getGreen() / 255f);
            innerColor.b(color.getBlue() / 255f);
            innerColor.a(opacity);
            NanoVG.nvgFillColor(vg, innerColor);
        }

        NanoVGRenderer.fill(vg);
    }

    /**
     * Renders preset color options
     */
    private void renderPresetColors(long vg, float x, float y, float width, float size, float opacity,
                                    int mouseX, int mouseY) {

        int colorsPerRow = Math.min(presetColors.length, 6);
        int rows = (int) Math.ceil(presetColors.length / (float)colorsPerRow);

        float totalWidth = colorsPerRow * (size + SPACING) - SPACING;
        float startX = x + (width - totalWidth) / 2;
        float startY = y;

        hoveredPreset = -1;

        for (int i = 0; i < presetColors.length; i++) {
            int row = i / colorsPerRow;
            int col = i % colorsPerRow;

            float presetX = startX + col * (size + SPACING);
            float presetY = startY + row * (size + SPACING);

            boolean isHovered = mouseX >= presetX && mouseX <= presetX + size &&
                    mouseY >= presetY && mouseY <= presetY + size;

            if (isHovered) {
                hoveredPreset = i;
            }

            renderPresetColor(vg, presetX, presetY, size, presetColors[i], isHovered, opacity);
        }
    }

    /**
     * Renders a single preset color option
     */
    private void renderPresetColor(long vg, float x, float y, float size, Color color, boolean hovered, float opacity) {
        float borderSize = hovered ? 1.5f : 0.5f;

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x - borderSize, y - borderSize,
                size + borderSize * 2, size + borderSize * 2, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor borderColor = NVGColor.calloc(stack);

            if (hovered) {
                borderColor.r(0.9f);
                borderColor.g(0.9f);
                borderColor.b(0.9f);
                borderColor.a(opacity);
            } else {
                borderColor.r(0.3f);
                borderColor.g(0.3f);
                borderColor.b(0.3f);
                borderColor.a(0.7f * opacity);
            }

            NanoVG.nvgFillColor(vg, borderColor);
        }

        NanoVGRenderer.fill(vg);

        if (color.getAlpha() < 255) {
            renderCheckerboard(vg, x, y, size, size, 3);
        }

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, size, size, CORNER_RADIUS - 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f);
            nvgColor.g(color.getGreen() / 255f);
            nvgColor.b(color.getBlue() / 255f);
            nvgColor.a(color.getAlpha() / 255f * opacity);

            NanoVG.nvgFillColor(vg, nvgColor);
        }

        NanoVGRenderer.fill(vg);
    }

    /**
     * Renders a checkerboard pattern for transparency visualization
     */
    private void renderCheckerboard(long vg, float x, float y, float width, float height, float cellSize) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        NanoVG.nvgSave(vg);
        NanoVG.nvgIntersectScissor(vg, x, y, width, height);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor color1 = NVGColor.calloc(stack);
            NVGColor color2 = NVGColor.calloc(stack);

            color1.r(0.8f);
            color1.g(0.8f);
            color1.b(0.8f);
            color1.a(1.0f);

            color2.r(0.6f);
            color2.g(0.6f);
            color2.b(0.6f);
            color2.a(1.0f);

            int cols = (int)(width / cellSize);
            int rows = (int)(height / cellSize);

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    boolean isEven = (row + col) % 2 == 0;

                    NanoVG.nvgBeginPath(vg);
                    NanoVG.nvgRect(vg, x + col * cellSize, y + row * cellSize, cellSize, cellSize);
                    NanoVG.nvgFillColor(vg, isEven ? color1 : color2);
                    NanoVG.nvgFill(vg);
                }
            }
        }

        NanoVG.nvgRestore(vg);
    }

    /**
     * Truncates text to fit within a specific width
     */
    private String truncateText(long vg, String text, float maxWidth) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);

        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, text);
        float textWidth = bounds[2] - bounds[0];

        if (textWidth <= maxWidth) {
            return text;
        }

        int charCount = text.length();
        while (charCount > 0) {
            String trimmed = text.substring(0, charCount) + "...";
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
    public float getExpandedHeight() {
        if (expanded) {
            return COLOR_PICKER_HEIGHT * (float)expandAnimation.getAnimationFactor();
        }
        return 0;
    }

    @Override
    public boolean isExpanded() {
        return expanded;
    }

    /**
     * Returns whether the color picker is in dragging state
     */
    public boolean isDragging() {
        return dragComponent != -1;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return;

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;

        float swatchX = x + width - COLOR_SWATCH_SIZE - NAME_PADDING;
        float swatchY = y + (SETTING_HEIGHT - COLOR_SWATCH_SIZE) / 2;

        if (mouseX >= swatchX && mouseX <= swatchX + COLOR_SWATCH_SIZE &&
                mouseY >= swatchY && mouseY <= swatchY + COLOR_SWATCH_SIZE) {
            expanded = !expanded;
            expandAnimation.setState(expanded);
            return;
        }

        if (expanded && expandAnimation.getAnimationFactor() > 0.5f) {
            float pickerY = y + SETTING_HEIGHT;
            float pickerSize = Math.min(SB_PICKER_SIZE, width - 20);
            float centerX = x + width / 2;
            float pickerX = centerX - pickerSize / 2;

            if (hoveredPreset != -1 && hoveredPreset < presetColors.length) {
                Color selectedColor = presetColors[hoveredPreset];
                float[] hsb = Color.RGBtoHSB(
                        selectedColor.getRed(),
                        selectedColor.getGreen(),
                        selectedColor.getBlue(), null);

                hue = hsb[0];
                saturation = hsb[1];
                brightness = hsb[2];
                setting.setValue(new Color(
                        selectedColor.getRed(),
                        selectedColor.getGreen(),
                        selectedColor.getBlue(),
                        (int)(alpha * 255)));
                return;
            }

            float sbPickerY = pickerY + SPACING;
            if (mouseX >= pickerX && mouseX <= pickerX + pickerSize &&
                    mouseY >= sbPickerY && mouseY <= sbPickerY + pickerSize) {
                dragComponent = 1; // Saturation/brightness
                saturation = (float)MathUtil.clamp((mouseX - pickerX) / pickerSize, 0, 1);
                brightness = 1.0f - (float)MathUtil.clamp((mouseY - sbPickerY) / pickerSize, 0, 1);
                setting.setValue(getCurrentColor());
                return;
            }

            float sliderY = sbPickerY + pickerSize + SPACING;
            float sliderWidth = pickerSize;
            float sliderX = pickerX;

            if (mouseY >= sliderY - 4 && mouseY <= sliderY + SLIDER_HEIGHT + 4) {
                if (mouseX >= sliderX && mouseX <= sliderX + sliderWidth) {
                    dragComponent = 0; // Hue
                    hue = (float)MathUtil.clamp((mouseX - sliderX) / sliderWidth, 0, 1);
                    setting.setValue(getCurrentColor());
                    return;
                }
            }

            float alphaY = sliderY + SLIDER_HEIGHT + SPACING;
            if (mouseY >= alphaY - 4 && mouseY <= alphaY + SLIDER_HEIGHT + 4) {
                if (mouseX >= sliderX && mouseX <= sliderX + sliderWidth) {
                    dragComponent = 2; // Alpha
                    alpha = (float)MathUtil.clamp((mouseX - sliderX) / sliderWidth, 0, 1);
                    setting.setValue(getCurrentColor());
                    return;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (dragComponent != -1) {
            dragComponent = -1;
            setting.setValue(getCurrentColor());
        }
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (dragComponent != -1) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y;
            float width = (float) getSize().x;

            float pickerSize = Math.min(SB_PICKER_SIZE, width - 20);
            float centerX = x + width / 2;
            float pickerX = centerX - pickerSize / 2;
            float pickerY = y + SETTING_HEIGHT + SPACING;

            switch (dragComponent) {
                case 0: // Hue
                    float sliderY = pickerY + pickerSize + SPACING;
                    float sliderWidth = pickerSize;
                    float sliderX = pickerX;

                    hue = (float)MathUtil.clamp((mouseX - sliderX) / sliderWidth, 0, 1);
                    setting.setValue(getCurrentColor());
                    break;

                case 1: // Saturation/brightness
                    saturation = (float)MathUtil.clamp((mouseX - pickerX) / pickerSize, 0, 1);
                    brightness = 1.0f - (float)MathUtil.clamp((mouseY - pickerY) / pickerSize, 0, 1);
                    setting.setValue(getCurrentColor());
                    break;

                case 2: // Alpha
                    float alphaY = pickerY + pickerSize + SPACING + SLIDER_HEIGHT + SPACING;
                    float alphaWidth = pickerSize;
                    float alphaX = pickerX;

                    alpha = (float)MathUtil.clamp((mouseX - alphaX) / alphaWidth, 0, 1);
                    setting.setValue(getCurrentColor());
                    break;
            }
        }
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (hovered && !expanded) {
            float scrollIncrement = 0.02f;
            hue = (hue - (float)verticalAmount * scrollIncrement) % 1.0f;
            if (hue < 0) hue += 1.0f;
            setting.setValue(getCurrentColor());
        }
    }
}