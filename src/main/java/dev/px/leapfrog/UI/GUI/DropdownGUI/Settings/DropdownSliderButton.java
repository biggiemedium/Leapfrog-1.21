package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.NumberSetting;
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

import java.text.DecimalFormat;

/**
 * Slider component for numeric settings with text at top and slider at bottom
 */
public class DropdownSliderButton extends DropdownSettingButton<Number> {

    private boolean sliding;
    private Animation hoverAnimation;
    private double targetProgress;
    private Animation sliderAnimation;

    private static final float SLIDER_HEIGHT = 4.5f;
    private static final float SLIDER_RADIUS = 2f;
    private static final float SLIDER_KNOB_RADIUS = 5f;
    private static final float TEXT_ROW_HEIGHT = 12f;
    private static final float VALUE_RIGHT_MARGIN = 14f; // Increased from 8f to 14f
    private static final float BOTTOM_PADDING = 3f;
    private static final float EXTENDED_HEIGHT = 26f;

    private final DecimalFormat df;
    private double animatedProgressLerp = 0;

    public DropdownSliderButton(Vec2d position, Vec2d size, NumberSetting setting) {
        super(position, size, setting);
        this.sliding = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);

        NumberSetting numSetting = (NumberSetting) setting;
        float progress = (numSetting.getValue().floatValue() - numSetting.getMin().floatValue()) /
                (numSetting.getMax().floatValue() - numSetting.getMin().floatValue());

        this.targetProgress = progress;
        this.sliderAnimation = new Animation(200, true, Easing.CUBIC_OUT);

        int decimalPlaces = setting.getDecimalPlaces() != null ?
                setting.getDecimalPlaces().intValue() : 2;

        StringBuilder pattern = new StringBuilder("0");
        if (decimalPlaces > 0) {
            pattern.append(".");
            for (int i = 0; i < decimalPlaces; i++) {
                pattern.append("0");
            }
        }
        this.df = new DecimalFormat(pattern.toString());
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        NumberSetting numSetting = (NumberSetting) setting;
        hoverAnimation.setState(hovered || sliding);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float hoverProgress = (float) hoverAnimation.getAnimationFactor();

        String valueText = df.format(numSetting.getValue().doubleValue());

        float nameX = x + NAME_PADDING;
        float nameY = y + TEXT_ROW_HEIGHT/2;

        float valueWidth = getTextWidth(vg, valueText, "regular_bold", 10f);
        float valueX = x + width - valueWidth - VALUE_RIGHT_MARGIN;
        float valueY = nameY;

        float nameMaxWidth = valueX - nameX - NAME_PADDING;

        float sliderX = x + NAME_PADDING;
        float sliderWidth = width - (NAME_PADDING * 2);
        float sliderY = y + TEXT_ROW_HEIGHT + 6;

        if (sliding) {
            float percentage = Math.max(0, Math.min(1, (float) ((mouseX - sliderX) / sliderWidth)));
            float min = numSetting.getMin().floatValue();
            float max = numSetting.getMax().floatValue();
            float newValue = min + (percentage * (max - min));

            int decimalPlaces = numSetting.getDecimalPlaces() != null ?
                    numSetting.getDecimalPlaces().intValue() : 2;
            double factor = Math.pow(10, decimalPlaces);
            newValue = (float)(Math.round(newValue * factor) / factor);

            numSetting.setValue(newValue);
            valueText = df.format(newValue);

            targetProgress = percentage;

            valueWidth = getTextWidth(vg, valueText, "regular_bold", 10f);
            valueX = x + width - valueWidth - VALUE_RIGHT_MARGIN;
        } else {
            float progress = (numSetting.getValue().floatValue() - numSetting.getMin().floatValue()) /
                    (numSetting.getMax().floatValue() - numSetting.getMin().floatValue());
            targetProgress = progress;
        }

        String settingName = truncateName(vg, setting.getName(), nameMaxWidth);
        renderSettingName(vg, settingName, nameX, nameY);

        renderValue(vg, valueText, valueX, valueY, hoverProgress);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, sliderX, sliderY, sliderWidth, SLIDER_HEIGHT, SLIDER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowColor = NVGColor.calloc(stack);
            shadowColor.r(0.1f);
            shadowColor.g(0.1f);
            shadowColor.b(0.12f);
            shadowColor.a(0.4f);

            NanoVG.nvgFillColor(vg, shadowColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg,
                sliderX + 0.5f,
                sliderY + 0.5f,
                sliderWidth - 1f,
                SLIDER_HEIGHT - 1f,
                SLIDER_RADIUS - 0.5f);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);
            bgColor.r(0.22f + hoverProgress * 0.08f);
            bgColor.g(0.22f + hoverProgress * 0.08f);
            bgColor.b(0.24f + hoverProgress * 0.08f);
            bgColor.a(0.9f);

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        double animatedProgress = sliding ? targetProgress :
                sliderAnimation.getCurrent(animatedProgressLerp, targetProgress);

        animatedProgressLerp = animatedProgress;

        float filledWidth = (float)(sliderWidth * animatedProgress);

        if (filledWidth > 1) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg,
                    sliderX,
                    sliderY,
                    filledWidth,
                    SLIDER_HEIGHT,
                    SLIDER_RADIUS);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor startColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 220), stack);
                NVGColor endColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(60, 190), stack);

                NVGPaint paint = NVGPaint.calloc(stack);
                NanoVG.nvgLinearGradient(vg, sliderX, sliderY, sliderX + filledWidth, sliderY,
                        startColor, endColor, paint);
                NanoVG.nvgFillPaint(vg, paint);
            }

            NanoVGRenderer.fill(vg);
        }

        float knobX = sliderX + filledWidth;
        float knobY = sliderY + SLIDER_HEIGHT/2;

        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, knobX + 0.5f, knobY + 0.5f, SLIDER_KNOB_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowColor = NVGColor.calloc(stack);
            shadowColor.r(0.1f);
            shadowColor.g(0.1f);
            shadowColor.b(0.1f);
            shadowColor.a(0.2f);

            NanoVG.nvgFillColor(vg, shadowColor);
        }

        NanoVGRenderer.fill(vg);

        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, knobX, knobY, SLIDER_KNOB_RADIUS * (1 + hoverProgress * 0.05f));

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor topColor = NVGColor.calloc(stack);
            topColor.r(1.0f);
            topColor.g(1.0f);
            topColor.b(1.0f);
            topColor.a(0.95f);

            NVGColor bottomColor = NVGColor.calloc(stack);
            bottomColor.r(0.92f);
            bottomColor.g(0.92f);
            bottomColor.b(0.94f);
            bottomColor.a(0.95f);

            NVGPaint paint = NVGPaint.calloc(stack);
            NanoVG.nvgLinearGradient(vg, knobX, knobY - SLIDER_KNOB_RADIUS, knobX, knobY + SLIDER_KNOB_RADIUS,
                    topColor, bottomColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);

        if (hoverProgress > 0.01f) {
            NanoVGRenderer.beginPath(vg);
            NanoVG.nvgCircle(vg, knobX, knobY, SLIDER_KNOB_RADIUS * 1.2f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor ringColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(30, (int)(50 * hoverProgress)), stack);
                NanoVG.nvgStrokeWidth(vg, 1f);
                NanoVG.nvgStrokeColor(vg, ringColor);
            }

            NanoVGRenderer.stroke(vg);
        }
    }

    private String truncateName(long vg, String name, float maxWidth) {
        float textWidth = getTextWidth(vg, name, "default", TEXT_SIZE);

        if (textWidth <= maxWidth) {
            return name;
        }

        int charCount = name.length();
        while (charCount > 0) {
            String trimmed = name.substring(0, charCount) + "...";
            float trimmedWidth = getTextWidth(vg, trimmed, "default", TEXT_SIZE);

            if (trimmedWidth <= maxWidth) {
                return trimmed;
            }
            charCount--;
        }

        return "...";
    }

    private float getTextWidth(long vg, String text, String fontName, float fontSize) {
        NanoVGRenderer.fontFace(vg, fontName);
        NanoVGRenderer.fontSize(vg, fontSize);
        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, text);
        return bounds[2] - bounds[0];
    }

    private void renderValue(long vg, String text, float x, float y, float hoverProgress) {
        NanoVGRenderer.fontFace(vg, "regular_bold");
        NanoVGRenderer.fontSize(vg, 10.0f);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.7f + hoverProgress * 0.2f);
            textColor.g(0.7f + hoverProgress * 0.2f);
            textColor.b(0.75f + hoverProgress * 0.2f);
            textColor.a(0.9f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, x, y, text);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered) {
            float sliderX = (float)getPosition().x + NAME_PADDING;
            float sliderWidth = (float)getSize().x - (NAME_PADDING * 2);
            float sliderY = (float)getPosition().y + TEXT_ROW_HEIGHT + 6;

            float expandedRadius = SLIDER_KNOB_RADIUS * 1.5f;
            if (mouseX >= sliderX - expandedRadius &&
                    mouseX <= sliderX + sliderWidth + expandedRadius &&
                    mouseY >= sliderY - expandedRadius &&
                    mouseY <= sliderY + SLIDER_HEIGHT + expandedRadius) {
                sliding = true;
                updateSliderValue(mouseX, sliderX, sliderWidth);
            }
        }
    }

    private void updateSliderValue(double mouseX, float sliderX, float sliderWidth) {
        NumberSetting numSetting = (NumberSetting) setting;
        float percentage = Math.max(0, Math.min(1, (float) ((mouseX - sliderX) / sliderWidth)));

        float min = numSetting.getMin().floatValue();
        float max = numSetting.getMax().floatValue();
        float newValue = min + (percentage * (max - min));

        int decimalPlaces = numSetting.getDecimalPlaces() != null ?
                numSetting.getDecimalPlaces().intValue() : 2;
        double factor = Math.pow(10, decimalPlaces);
        newValue = (float)(Math.round(newValue * factor) / factor);

        numSetting.setValue(newValue);
        targetProgress = percentage;
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        sliding = false;
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (hovered) {
            NumberSetting numSetting = (NumberSetting) setting;
            float min = numSetting.getMin().floatValue();
            float max = numSetting.getMax().floatValue();

            float step = (max - min) / 100f;
            int decimalPlaces = numSetting.getDecimalPlaces() != null ?
                    numSetting.getDecimalPlaces().intValue() : 2;

            if (decimalPlaces > 0) {
                step = Math.min(step, (float) (1.0 / Math.pow(10, decimalPlaces - 1)));
            }

            float newValue = numSetting.getValue().floatValue() - (float)verticalAmount * step;
            newValue = Math.max(min, Math.min(max, newValue));

            double factor = Math.pow(10, decimalPlaces);
            newValue = (float)(Math.round(newValue * factor) / factor);

            numSetting.setValue(newValue);

            targetProgress = (newValue - min) / (max - min);
        }
    }

    /**
     * Override to return extended height for slider settings
     */
    @Override
    public Vec2d getSize() {
        Vec2d originalSize = super.getSize();
        return new Vec2d(originalSize.x, EXTENDED_HEIGHT);
    }
}