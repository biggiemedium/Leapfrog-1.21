package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.awt.Color;

/**
 * Color picker button
 */
public class DropdownColorButton extends DropdownSettingButton<Color> {

    private boolean expanded;
    private Animation hoverAnimation;
    private Animation expandAnimation;
    private static final float COLOR_SWATCH_SIZE = 12f;
    private static final float COLOR_PREVIEW_SIZE = 36f;
    private static final float COLOR_PICKER_HEIGHT = 80f;
    private static final float CORNER_RADIUS = 3.0f;

    private boolean dragging = false;
    private int draggingComponent = -1; // 0=hue, 1=saturation/brightness, 2=alpha

    private float hue = 0f;
    private float saturation = 1f;
    private float brightness = 1f;
    private float alpha = 1f;

    public DropdownColorButton(Vec2d position, Vec2d size, ColorSetting setting) {
        super(position, size, setting);
        this.expanded = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);
        this.expandAnimation = new Animation(200, false, Easing.CUBIC_OUT);
        updateHSBFromColor(setting.getValue());
    }

    private void updateHSBFromColor(Color color) {
        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        this.alpha = color.getAlpha() / 255f;
    }

    private Color getCurrentColor() {
        Color rgb = Color.getHSBColor(hue, saturation, brightness);
        return new Color(rgb.getRed(), rgb.getGreen(), rgb.getBlue(), (int)(alpha * 255));
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        hoverAnimation.setState(hovered);
        expandAnimation.setState(expanded);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float hoverProgress = (float) hoverAnimation.getAnimationFactor();
        float expandProgress = (float) expandAnimation.getAnimationFactor();

        float swatchX = x + width - COLOR_SWATCH_SIZE - NAME_PADDING;
        float swatchY = y + (SETTING_HEIGHT - COLOR_SWATCH_SIZE) / 2;

        float nameMaxWidth = width - COLOR_SWATCH_SIZE - (NAME_PADDING * 3);
        String settingName = truncateName(vg, setting.getName(), nameMaxWidth);

        float nameY = y + SETTING_HEIGHT/2;
        renderSettingName(vg, settingName, x + NAME_PADDING, nameY);

        // Draw color swatch border
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, swatchX - 1, swatchY - 1,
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

        // Draw color swatch
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, swatchX, swatchY,
                COLOR_SWATCH_SIZE, COLOR_SWATCH_SIZE, CORNER_RADIUS - 0.5f);

        Color currentColor = setting.getValue();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(currentColor.getRed() / 255f);
            nvgColor.g(currentColor.getGreen() / 255f);
            nvgColor.b(currentColor.getBlue() / 255f);
            nvgColor.a(currentColor.getAlpha() / 255f);

            NanoVG.nvgFillColor(vg, nvgColor);
        }

        NanoVGRenderer.fill(vg);

        // Draw expanded color picker
        if (expandProgress > 0.01f) {
            float expandedHeight = COLOR_PICKER_HEIGHT * expandProgress;
            float pickerY = y + SETTING_HEIGHT;

            // Background
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, pickerY, width, expandedHeight, CORNER_RADIUS);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor bgColor = NVGColor.calloc(stack);
                bgColor.r(0.15f);
                bgColor.g(0.15f);
                bgColor.b(0.16f);
                bgColor.a(0.95f);

                NanoVG.nvgFillColor(vg, bgColor);
            }

            NanoVGRenderer.fill(vg);

            if (expandProgress > 0.5f) {
                float fadeIn = (expandProgress - 0.5f) * 2f;

                // Color preview
                float previewX = x + width/2 - COLOR_PREVIEW_SIZE/2;
                float previewY = pickerY + 8;

                // Draw checkerboard pattern for transparency
                renderCheckerboard(vg, previewX, previewY, COLOR_PREVIEW_SIZE, COLOR_PREVIEW_SIZE, 4);

                // Draw color preview
                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.roundedRect(vg, previewX, previewY,
                        COLOR_PREVIEW_SIZE, COLOR_PREVIEW_SIZE, CORNER_RADIUS);

                try (MemoryStack stack = MemoryStack.stackPush()) {
                    NVGColor nvgColor = NVGColor.calloc(stack);
                    nvgColor.r(currentColor.getRed() / 255f);
                    nvgColor.g(currentColor.getGreen() / 255f);
                    nvgColor.b(currentColor.getBlue() / 255f);
                    nvgColor.a(currentColor.getAlpha() / 255f);

                    NanoVG.nvgFillColor(vg, nvgColor);
                }

                NanoVGRenderer.fill(vg);

                // Draw sliders
                float sliderY = pickerY + COLOR_PREVIEW_SIZE + 16;
                float sliderWidth = width - NAME_PADDING * 2;
                float sliderX = x + NAME_PADDING;

                // Draw hue slider
                renderHueSlider(vg, sliderX, sliderY, sliderWidth, 8, fadeIn);

                // Draw alpha slider
                renderAlphaSlider(vg, sliderX, sliderY + 16, sliderWidth, 8, fadeIn);

                // Update color value from HSB if dragging
                if (dragging) {
                    setting.setValue(getCurrentColor());
                }
            }
        }
    }

    private void renderCheckerboard(long vg, float x, float y, float width, float height, float cellSize) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.rect(vg, x, y, width, height);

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
                    NanoVG.nvgRect(vg,
                            x + col * cellSize,
                            y + row * cellSize,
                            cellSize, cellSize);

                    NanoVG.nvgFillColor(vg, isEven ? color1 : color2);
                    NanoVG.nvgFill(vg);
                }
            }
        }
    }

    private void renderHueSlider(long vg, float x, float y, float width, float height, float opacity) {
        // Draw hue slider background
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (int i = 0; i < width; i++) {
                float hueVal = i / width;
                Color hueColor = Color.getHSBColor(hueVal, 1.0f, 1.0f);

                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.rect(vg, x + i, y, 1, height);

                NVGColor nvgColor = NVGColor.calloc(stack);
                nvgColor.r(hueColor.getRed() / 255f);
                nvgColor.g(hueColor.getGreen() / 255f);
                nvgColor.b(hueColor.getBlue() / 255f);
                nvgColor.a(opacity);

                NanoVG.nvgFillColor(vg, nvgColor);
                NanoVG.nvgFill(vg);
            }
        }

        // Draw hue slider knob
        float knobX = x + (hue * width);
        float knobY = y + height/2;
        float knobRadius = height * 0.8f;

        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, knobX, knobY, knobRadius);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor knobColor = NVGColor.calloc(stack);
            knobColor.r(1.0f);
            knobColor.g(1.0f);
            knobColor.b(1.0f);
            knobColor.a(opacity);

            NanoVG.nvgStrokeWidth(vg, 2.0f);
            NanoVG.nvgStrokeColor(vg, knobColor);
            NanoVG.nvgStroke(vg);
        }
    }

    private void renderAlphaSlider(long vg, float x, float y, float width, float height, float opacity) {
        // Draw checkerboard pattern for transparency
        renderCheckerboard(vg, x, y, width, height, 4);

        // Draw alpha gradient
        Color baseColor = Color.getHSBColor(hue, saturation, brightness);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (int i = 0; i < width; i++) {
                float alphaVal = i / width;

                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.rect(vg, x + i, y, 1, height);

                NVGColor nvgColor = NVGColor.calloc(stack);
                nvgColor.r(baseColor.getRed() / 255f);
                nvgColor.g(baseColor.getGreen() / 255f);
                nvgColor.b(baseColor.getBlue() / 255f);
                nvgColor.a(alphaVal * opacity);

                NanoVG.nvgFillColor(vg, nvgColor);
                NanoVG.nvgFill(vg);
            }
        }

        // Draw alpha slider knob
        float knobX = x + (alpha * width);
        float knobY = y + height/2;
        float knobRadius = height * 0.8f;

        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, knobX, knobY, knobRadius);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor knobColor = NVGColor.calloc(stack);
            knobColor.r(1.0f);
            knobColor.g(1.0f);
            knobColor.b(1.0f);
            knobColor.a(opacity);

            NanoVG.nvgStrokeWidth(vg, 2.0f);
            NanoVG.nvgStrokeColor(vg, knobColor);
            NanoVG.nvgStroke(vg);
        }
    }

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
        if (button == 0) {
            float x = (float) getPosition().x;
            float y = (float) getPosition().y;
            float width = (float) getSize().x;

            // Check if clicked on the color swatch to expand
            float swatchX = x + width - COLOR_SWATCH_SIZE - NAME_PADDING;
            float swatchY = y + (SETTING_HEIGHT - COLOR_SWATCH_SIZE) / 2;

            if (mouseX >= swatchX && mouseX <= swatchX + COLOR_SWATCH_SIZE &&
                    mouseY >= swatchY && mouseY <= swatchY + COLOR_SWATCH_SIZE) {
                expanded = !expanded;
                expandAnimation.setState(expanded);
                return;
            }

            // Check if expanded and clicked on slider
            if (expanded && expandAnimation.getAnimationFactor() > 0.5f) {
                float pickerY = y + SETTING_HEIGHT;
                float sliderY = pickerY + COLOR_PREVIEW_SIZE + 16;
                float sliderWidth = width - NAME_PADDING * 2;
                float sliderX = x + NAME_PADDING;
                float sliderHeight = 8f;

                // Check hue slider
                if (mouseY >= sliderY && mouseY <= sliderY + sliderHeight) {
                    if (mouseX >= sliderX && mouseX <= sliderX + sliderWidth) {
                        dragging = true;
                        draggingComponent = 0; // hue
                        hue = (float)MathUtil.clamp((float) (mouseX - sliderX) / sliderWidth, 0, 1);
                        setting.setValue(getCurrentColor());
                        return;
                    }
                }

                // Check alpha slider
                sliderY += 16;
                if (mouseY >= sliderY && mouseY <= sliderY + sliderHeight) {
                    if (mouseX >= sliderX && mouseX <= sliderX + sliderWidth) {
                        dragging = true;
                        draggingComponent = 2; // alpha
                        alpha = (float)MathUtil.clamp((float) (mouseX - sliderX) / sliderWidth, 0, 1);
                        setting.setValue(getCurrentColor());
                        return;
                    }
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        draggingComponent = -1;
    }

    public void mouseMoved(double mouseX, double mouseY) {
        if (dragging) {
            float x = (float) getPosition().x;
            float width = (float) getSize().x;
            float sliderWidth = width - NAME_PADDING * 2;
            float sliderX = x + NAME_PADDING;

            switch (draggingComponent) {
                case 0:
                    hue = (float)MathUtil.clamp((float) (mouseX - sliderX) / sliderWidth, 0, 1);
                    break;
                case 2:
                    alpha = (float) MathUtil.clamp((float) (mouseX - sliderX) / sliderWidth, 0, 1);
                    break;
            }

            setting.setValue(getCurrentColor());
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