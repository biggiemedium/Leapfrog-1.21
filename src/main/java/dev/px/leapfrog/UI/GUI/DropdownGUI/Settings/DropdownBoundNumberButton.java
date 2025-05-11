package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.BoundNumberSetting;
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
 * Range slider for BoundNumberSetting
 */
public class DropdownBoundNumberButton extends DropdownSettingButton<Number> {

    private boolean slidingFirst;
    private boolean slidingSecond;
    private Animation hoverAnimation;
    private double firstTarget;
    private double secondTarget;
    private Animation sliderAnimation;

    private static final float SLIDER_HEIGHT = 4f;
    private static final float SLIDER_RADIUS = 2f;
    private static final float SLIDER_KNOB_RADIUS = 4.5f;
    private static final float SLIDER_TOP_MARGIN = 14f;
    private static final float VALUE_RIGHT_MARGIN = 8f;
    private final DecimalFormat df;

    private double animatedFirstKnob = 0;
    private double animatedSecondKnob = 0;

    public DropdownBoundNumberButton(Vec2d position, Vec2d size, BoundNumberSetting setting) {
        super(position, size, setting);
        this.slidingFirst = false;
        this.slidingSecond = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);

        BoundNumberSetting boundSetting = (BoundNumberSetting) setting;
        float firstProgress = (boundSetting.getValue().floatValue() - boundSetting.getMin().floatValue()) /
                (boundSetting.getMax().floatValue() - boundSetting.getMin().floatValue());
        float secondProgress = (boundSetting.getSecondValue().floatValue() - boundSetting.getMin().floatValue()) /
                (boundSetting.getMax().floatValue() - boundSetting.getMin().floatValue());

        this.firstTarget = firstProgress;
        this.secondTarget = secondProgress;
        this.sliderAnimation = new Animation(200, true, Easing.CUBIC_OUT);

        this.animatedFirstKnob = firstProgress;
        this.animatedSecondKnob = secondProgress;

        int decimalPlaces = boundSetting.getDecimalPlaces() != null ?
                boundSetting.getDecimalPlaces().intValue() : 2;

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
        BoundNumberSetting boundSetting = (BoundNumberSetting) setting;
        hoverAnimation.setState(hovered || slidingFirst || slidingSecond);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float hoverProgress = (float) hoverAnimation.getAnimationFactor();

        // Get value texts
        String firstValueText = df.format(boundSetting.getValue().doubleValue());
        String secondValueText = df.format(boundSetting.getSecondValue().doubleValue());
        String rangeText = firstValueText + " - " + secondValueText;

        float nameX = x + NAME_PADDING;
        float nameY = y + 9f;

        float valueWidth = getTextWidth(vg, rangeText, "regular_bold", 10f);
        float valueX = x + width - valueWidth - VALUE_RIGHT_MARGIN;
        float valueY = nameY;

        float nameMaxWidth = valueX - nameX - NAME_PADDING;

        float sliderX = x + NAME_PADDING;
        float sliderWidth = width - (NAME_PADDING * 2);
        float sliderY = y + SLIDER_TOP_MARGIN;

        // Update values if sliding
        if (slidingFirst || slidingSecond) {
            float percentage = Math.max(0, Math.min(1, (float) ((mouseX - sliderX) / sliderWidth)));
            float min = boundSetting.getMin().floatValue();
            float max = boundSetting.getMax().floatValue();
            float newValue = min + (percentage * (max - min));

            int decimalPlaces = boundSetting.getDecimalPlaces() != null ?
                    boundSetting.getDecimalPlaces().intValue() : 2;
            double factor = Math.pow(10, decimalPlaces);
            newValue = (float)(Math.round(newValue * factor) / factor);

            if (slidingFirst) {
                if (newValue <= boundSetting.getSecondValue().floatValue()) {
                    boundSetting.setValue(newValue);
                    firstTarget = percentage;
                } else {
                    // First knob can't go beyond second knob
                    boundSetting.setValue(boundSetting.getSecondValue());
                    firstTarget = secondTarget;
                }
            } else {
                if (newValue >= boundSetting.getValue().floatValue()) {
                    boundSetting.setSecondValue(newValue);
                    secondTarget = percentage;
                } else {
                    // Second knob can't go below first knob
                    boundSetting.setSecondValue(boundSetting.getValue());
                    secondTarget = firstTarget;
                }
            }

            firstValueText = df.format(boundSetting.getValue().doubleValue());
            secondValueText = df.format(boundSetting.getSecondValue().doubleValue());
            rangeText = firstValueText + " - " + secondValueText;

            valueWidth = getTextWidth(vg, rangeText, "regular_bold", 10f);
            valueX = x + width - valueWidth - VALUE_RIGHT_MARGIN;
        } else {
            // Update targets based on current values
            float firstProgress = (boundSetting.getValue().floatValue() - boundSetting.getMin().floatValue()) /
                    (boundSetting.getMax().floatValue() - boundSetting.getMin().floatValue());
            float secondProgress = (boundSetting.getSecondValue().floatValue() - boundSetting.getMin().floatValue()) /
                    (boundSetting.getMax().floatValue() - boundSetting.getMin().floatValue());

            firstTarget = firstProgress;
            secondTarget = secondProgress;
        }

        // Animate knob positions
        animatedFirstKnob = sliderAnimation.getCurrent(animatedFirstKnob, firstTarget);
        animatedSecondKnob = sliderAnimation.getCurrent(animatedSecondKnob, secondTarget);

        String settingName = truncateName(vg, setting.getName(), nameMaxWidth);
        renderSettingName(vg, settingName, nameX, nameY);

        renderValue(vg, rangeText, valueX, valueY, hoverProgress);

        // Draw slider track background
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

        // Draw inner track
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

        // Calculate filled portion of slider range
        float firstX = (float)(sliderX + sliderWidth * animatedFirstKnob);
        float secondX = (float)(sliderX + sliderWidth * animatedSecondKnob);
        float rangeWidth = secondX - firstX;

        // Draw filled range part of slider
        if (rangeWidth > 1) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg,
                    firstX,
                    sliderY,
                    rangeWidth,
                    SLIDER_HEIGHT,
                    SLIDER_RADIUS);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor startColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 220), stack);
                NVGColor endColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(60, 190), stack);

                NVGPaint paint = NVGPaint.calloc(stack);
                NanoVG.nvgLinearGradient(vg, firstX, sliderY, secondX, sliderY,
                        startColor, endColor, paint);
                NanoVG.nvgFillPaint(vg, paint);
            }

            NanoVGRenderer.fill(vg);
        }

        // Draw first knob with shadow
        float knobY = sliderY + SLIDER_HEIGHT/2;

        // First knob shadow
        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, firstX + 0.5f, knobY + 0.5f, SLIDER_KNOB_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowColor = NVGColor.calloc(stack);
            shadowColor.r(0.1f);
            shadowColor.g(0.1f);
            shadowColor.b(0.1f);
            shadowColor.a(0.2f);

            NanoVG.nvgFillColor(vg, shadowColor);
        }

        NanoVGRenderer.fill(vg);

        // First knob body
        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, firstX, knobY, SLIDER_KNOB_RADIUS * (1 + (slidingFirst ? 0.08f : 0)));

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
            NanoVG.nvgLinearGradient(vg, firstX, knobY - SLIDER_KNOB_RADIUS, firstX, knobY + SLIDER_KNOB_RADIUS,
                    topColor, bottomColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);

        // First knob highlight when sliding
        if (slidingFirst) {
            NanoVGRenderer.beginPath(vg);
            NanoVG.nvgCircle(vg, firstX, knobY, SLIDER_KNOB_RADIUS * 1.2f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor ringColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(30, 50), stack);
                NanoVG.nvgStrokeWidth(vg, 1f);
                NanoVG.nvgStrokeColor(vg, ringColor);
            }

            NanoVGRenderer.stroke(vg);
        }

        // Second knob shadow
        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, secondX + 0.5f, knobY + 0.5f, SLIDER_KNOB_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor shadowColor = NVGColor.calloc(stack);
            shadowColor.r(0.1f);
            shadowColor.g(0.1f);
            shadowColor.b(0.1f);
            shadowColor.a(0.2f);

            NanoVG.nvgFillColor(vg, shadowColor);
        }

        NanoVGRenderer.fill(vg);

        // Second knob body
        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgCircle(vg, secondX, knobY, SLIDER_KNOB_RADIUS * (1 + (slidingSecond ? 0.08f : 0)));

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
            NanoVG.nvgLinearGradient(vg, secondX, knobY - SLIDER_KNOB_RADIUS, secondX, knobY + SLIDER_KNOB_RADIUS,
                    topColor, bottomColor, paint);
            NanoVG.nvgFillPaint(vg, paint);
        }

        NanoVGRenderer.fill(vg);

        // Second knob highlight when sliding
        if (slidingSecond) {
            NanoVGRenderer.beginPath(vg);
            NanoVG.nvgCircle(vg, secondX, knobY, SLIDER_KNOB_RADIUS * 1.2f);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor ringColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(60, 50), stack);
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
            BoundNumberSetting boundSetting = (BoundNumberSetting) setting;
            float sliderX = (float)getPosition().x + NAME_PADDING;
            float sliderWidth = (float)getSize().x - (NAME_PADDING * 2);
            float sliderY = (float)getPosition().y + SLIDER_TOP_MARGIN;

            float expandedRadius = SLIDER_KNOB_RADIUS * 1.5f;

            if (mouseY >= sliderY - expandedRadius && mouseY <= sliderY + SLIDER_HEIGHT + expandedRadius) {
                // Calculate knob positions
                float firstKnobX = sliderX + (float)(sliderWidth * animatedFirstKnob);
                float secondKnobX = sliderX + (float)(sliderWidth * animatedSecondKnob);

                // Check if clicked near first knob
                if (Math.abs(mouseX - firstKnobX) <= expandedRadius) {
                    slidingFirst = true;
                    updateKnobValue(mouseX, sliderX, sliderWidth, true);
                    return;
                }

                // Check if clicked near second knob
                if (Math.abs(mouseX - secondKnobX) <= expandedRadius) {
                    slidingSecond = true;
                    updateKnobValue(mouseX, sliderX, sliderWidth, false);
                    return;
                }

                // If clicked between knobs, decide which one to move
                if (mouseX >= firstKnobX && mouseX <= secondKnobX) {
                    if (mouseX - firstKnobX < secondKnobX - mouseX) {
                        slidingFirst = true;
                    } else {
                        slidingSecond = true;
                    }
                } else if (mouseX < firstKnobX) {
                    slidingFirst = true;
                } else {
                    slidingSecond = true;
                }

                updateKnobValue(mouseX, sliderX, sliderWidth, slidingFirst);
            }
        }
    }

    private void updateKnobValue(double mouseX, float sliderX, float sliderWidth, boolean isFirst) {
        BoundNumberSetting boundSetting = (BoundNumberSetting) setting;
        float percentage = Math.max(0, Math.min(1, (float)((mouseX - sliderX) / sliderWidth)));

        float min = boundSetting.getMin().floatValue();
        float max = boundSetting.getMax().floatValue();
        float newValue = min + (percentage * (max - min));

        int decimalPlaces = boundSetting.getDecimalPlaces() != null ?
                boundSetting.getDecimalPlaces().intValue() : 2;
        double factor = Math.pow(10, decimalPlaces);
        newValue = (float)(Math.round(newValue * factor) / factor);

        if (isFirst) {
            // First knob can't go beyond second
            if (newValue <= boundSetting.getSecondValue().floatValue()) {
                boundSetting.setValue(newValue);
                firstTarget = percentage;
            } else {
                boundSetting.setValue(boundSetting.getSecondValue());
                firstTarget = secondTarget;
            }
        } else {
            // Second knob can't go below first
            if (newValue >= boundSetting.getValue().floatValue()) {
                boundSetting.setSecondValue(newValue);
                secondTarget = percentage;
            } else {
                boundSetting.setSecondValue(boundSetting.getValue());
                secondTarget = firstTarget;
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        slidingFirst = false;
        slidingSecond = false;
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (hovered) {
            BoundNumberSetting boundSetting = (BoundNumberSetting) setting;
            float min = boundSetting.getMin().floatValue();
            float max = boundSetting.getMax().floatValue();

            float step = (max - min) / 100f;
            int decimalPlaces = boundSetting.getDecimalPlaces() != null ?
                    boundSetting.getDecimalPlaces().intValue() : 2;

            if (decimalPlaces > 0) {
                step = Math.min(step, (float) (1.0 / Math.pow(10, decimalPlaces - 1)));
            }

            // Determine which knob to scroll based on mouse position
            float sliderX = (float)getPosition().x + NAME_PADDING;
            float sliderWidth = (float)getSize().x - (NAME_PADDING * 2);
            float firstKnobX = sliderX + (float)(sliderWidth * animatedFirstKnob);
            float secondKnobX = sliderX + (float)(sliderWidth * animatedSecondKnob);

            if (mouseX < (firstKnobX + secondKnobX) / 2) {
                // Scroll first knob
                float newValue = boundSetting.getValue().floatValue() - (float)verticalAmount * step;
                newValue = Math.max(min, Math.min(boundSetting.getSecondValue().floatValue(), newValue));

                double factor = Math.pow(10, decimalPlaces);
                newValue = (float)(Math.round(newValue * factor) / factor);

                boundSetting.setValue(newValue);
                firstTarget = (newValue - min) / (max - min);
            } else {
                // Scroll second knob
                float newValue = boundSetting.getSecondValue().floatValue() - (float)verticalAmount * step;
                newValue = Math.max(boundSetting.getValue().floatValue(), Math.min(max, newValue));

                double factor = Math.pow(10, decimalPlaces);
                newValue = (float)(Math.round(newValue * factor) / factor);

                boundSetting.setSecondValue(newValue);
                secondTarget = (newValue - min) / (max - min);
            }
        }
    }
}