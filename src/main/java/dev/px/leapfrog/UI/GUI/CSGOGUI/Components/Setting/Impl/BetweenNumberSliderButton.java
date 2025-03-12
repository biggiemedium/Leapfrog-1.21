package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.BoundNumberSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import java.awt.Color;
import java.text.DecimalFormat;

public class BetweenNumberSliderButton extends SettingButton<Number> {

    private static final float CORNER_RADIUS = 4f;
    private static final float SLIDER_CORNER_RADIUS = 2f;
    private static final float KNOB_CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float SLIDER_WIDTH = 60f;
    private static final float SLIDER_HEIGHT = 4f;
    private static final float SLIDER_KNOB_SIZE = 8f;
    private static final float SLIDER_PADDING = 5f;
    private static final float SLIDERS_SPACING = 2f;

    private final BoundNumberSetting setting;
    private final Animation hoverAnimation;
    private boolean isDraggingMin;
    private boolean isDraggingMax;
    private DecimalFormat decimalFormat;

    public BetweenNumberSliderButton(Vec2d position, Vec2d size, BoundNumberSetting setting) {
        super(position, size, setting);
        this.setting = setting;
        this.hoverAnimation = new Animation(200f, false, Easing.LINEAR);
        this.isDraggingMin = false;
        this.isDraggingMax = false;
        updateDecimalFormat();
    }

    private void updateDecimalFormat() {
        StringBuilder pattern = new StringBuilder("0");
        int decimalPlaces = setting.getDecimalPlaces().intValue();
        if (decimalPlaces > 0) {
            pattern.append(".");
            pattern.append("0".repeat(decimalPlaces));
        }
        this.decimalFormat = new DecimalFormat(pattern.toString());
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered2(mouseX, mouseY);
        hoverAnimation.setState(isHovered);

        // Update values if dragging
        if (isDraggingMin) {
            updateMinValue(mouseX);
        }
        if (isDraggingMax) {
            updateMaxValue(mouseX);
        }

        // Draw hover effect
        if (isHovered) {
            RenderUtil.drawRoundedRectShader(
                    context.getMatrices(),
                    (float) getPosition().x - 1f,
                    (float) getPosition().y - 1f,
                    (float) getSize().x + 2f,
                    (float) getSize().y + 2f,
                    CORNER_RADIUS,
                    255,
                    Color.WHITE
            );
        }

        // Draw base background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                CORNER_RADIUS,
                255,
                new Color(30, 30, 30)
        );

        // Calculate slider positions
        float sliderX = (float) (getPosition().x + getSize().x - SLIDER_WIDTH - SLIDER_PADDING);
        float minSliderY = (float) (getPosition().y + (getSize().y / 2) - SLIDERS_SPACING - SLIDER_HEIGHT);
        float maxSliderY = (float) (getPosition().y + (getSize().y / 2) + SLIDERS_SPACING);

        // Draw min slider background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                sliderX,
                minSliderY,
                SLIDER_WIDTH,
                SLIDER_HEIGHT,
                SLIDER_CORNER_RADIUS,
                255,
                new Color(20, 20, 20)
        );

        // Draw max slider background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                sliderX,
                maxSliderY,
                SLIDER_WIDTH,
                SLIDER_HEIGHT,
                SLIDER_CORNER_RADIUS,
                255,
                new Color(20, 20, 20)
        );

        // Calculate progress for both sliders
        float minProgress = calculateProgress(setting.getValue().doubleValue());
        float maxProgress = calculateProgress(setting.getSecondValue().doubleValue());

        // Draw filled portion of min slider
        RenderUtil.drawRoundedRectShaderClientColor(
                context.getMatrices(),
                sliderX,
                minSliderY,
                SLIDER_WIDTH * minProgress,
                SLIDER_HEIGHT,
                SLIDER_CORNER_RADIUS,
                255
        );

        // Draw filled portion of max slider
        RenderUtil.drawRoundedRectShaderClientColor(
                context.getMatrices(),
                sliderX,
                maxSliderY,
                SLIDER_WIDTH * maxProgress,
                SLIDER_HEIGHT,
                SLIDER_CORNER_RADIUS,
                255
        );

        // Draw slider knobs
        float minKnobX = sliderX + (SLIDER_WIDTH * minProgress) - (SLIDER_KNOB_SIZE / 2);
        float maxKnobX = sliderX + (SLIDER_WIDTH * maxProgress) - (SLIDER_KNOB_SIZE / 2);

        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                minKnobX,
                minSliderY + (SLIDER_HEIGHT / 2) - (SLIDER_KNOB_SIZE / 2),
                SLIDER_KNOB_SIZE,
                SLIDER_KNOB_SIZE,
                KNOB_CORNER_RADIUS,
                255,
                Color.WHITE
        );

        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                maxKnobX,
                maxSliderY + (SLIDER_HEIGHT / 2) - (SLIDER_KNOB_SIZE / 2),
                SLIDER_KNOB_SIZE,
                SLIDER_KNOB_SIZE,
                KNOB_CORNER_RADIUS,
                255,
                Color.WHITE
        );

        // Draw setting name
        String settingName = setting.getName();
        FontUtil.regular_bold16.drawString(
                context.getMatrices(),
                settingName,
                (float) getPosition().x + TEXT_PADDING,
                (float) getPosition().y + (getSize().y / 2) - (FontUtil.regular_bold16.getFontHeight(settingName) / 2),
                new Color(255, 255, 255).getRGB()
        );

        String minValueText = "min: " + decimalFormat.format(setting.getValue());
        String maxValueText = "max: " + decimalFormat.format(setting.getSecondValue());
        float valueWidth = Math.max(
                FontUtil.regular12.getStringWidth(minValueText),
                FontUtil.regular12.getStringWidth(maxValueText)
        );

        FontUtil.regular12.drawString(
                context.getMatrices(),
                minValueText,
                sliderX - valueWidth - 5,
                minSliderY + (SLIDER_HEIGHT / 2) - (FontUtil.regular12.getFontHeight(minValueText) / 2),
                new Color(150, 150, 150).getRGB()
        );

        FontUtil.regular12.drawString(
                context.getMatrices(),
                maxValueText,
                sliderX - valueWidth - 5,
                maxSliderY + (SLIDER_HEIGHT / 2) - (FontUtil.regular12.getFontHeight(maxValueText) / 2),
                new Color(150, 150, 150).getRGB()
        );
    }

    private float calculateProgress(double value) {
        return (float) ((value - setting.getMin().doubleValue()) /
                (setting.getMax().doubleValue() - setting.getMin().doubleValue()));
    }

    private void updateMinValue(double mouseX) {
        float sliderX = (float) (getPosition().x + getSize().x - SLIDER_WIDTH - SLIDER_PADDING);
        float relativeX = (float) (mouseX - sliderX);
        float progress = Math.max(0, Math.min(1, relativeX / SLIDER_WIDTH));

        double value = setting.getMin().doubleValue() +
                (progress * (setting.getMax().doubleValue() - setting.getMin().doubleValue()));

        // Round according to decimal places
        value = roundToDecimalPlaces(value);

        // Ensure min doesn't exceed max
        value = Math.min(value, setting.getSecondValue().doubleValue());

        setting.setValue(value);
    }

    private void updateMaxValue(double mouseX) {
        float sliderX = (float) (getPosition().x + getSize().x - SLIDER_WIDTH - SLIDER_PADDING);
        float relativeX = (float) (mouseX - sliderX);
        float progress = Math.max(0, Math.min(1, relativeX / SLIDER_WIDTH));

        double value = setting.getMin().doubleValue() +
                (progress * (setting.getMax().doubleValue() - setting.getMin().doubleValue()));

        // Round according to decimal places
        value = roundToDecimalPlaces(value);

        // Ensure max doesn't go below min
        value = Math.max(value, setting.getValue().doubleValue());

        setting.setSecondValue(value);
    }

    private double roundToDecimalPlaces(double value) {
        int decimalPlaces = setting.getDecimalPlaces().intValue();
        double factor = Math.pow(10, decimalPlaces);
        return Math.round(value * factor) / factor;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (isMinSliderHovered(mouseX, mouseY)) {
                isDraggingMin = true;
            } else if (isMaxSliderHovered(mouseX, mouseY)) {
                isDraggingMax = true;
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        isDraggingMin = false;
        isDraggingMax = false;
    }

    private boolean isMinSliderHovered(double mouseX, double mouseY) {
        float sliderX = (float) (getPosition().x + getSize().x - SLIDER_WIDTH - SLIDER_PADDING);
        float sliderY = (float) (getPosition().y + (getSize().y / 2) - SLIDERS_SPACING - SLIDER_HEIGHT);
        return mouseX >= sliderX && mouseX <= sliderX + SLIDER_WIDTH &&
                mouseY >= sliderY - SLIDER_KNOB_SIZE/2 && mouseY <= sliderY + SLIDER_HEIGHT + SLIDER_KNOB_SIZE/2;
    }

    private boolean isMaxSliderHovered(double mouseX, double mouseY) {
        float sliderX = (float) (getPosition().x + getSize().x - SLIDER_WIDTH - SLIDER_PADDING);
        float sliderY = (float) (getPosition().y + (getSize().y / 2) + SLIDERS_SPACING);
        return mouseX >= sliderX && mouseX <= sliderX + SLIDER_WIDTH &&
                mouseY >= sliderY - SLIDER_KNOB_SIZE/2 && mouseY <= sliderY + SLIDER_HEIGHT + SLIDER_KNOB_SIZE/2;
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }
}