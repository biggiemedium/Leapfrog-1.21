package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import java.awt.Color;
import java.text.DecimalFormat;

public class NumberSliderButton extends SettingButton<Number> {

    private static final float CORNER_RADIUS = 4f;
    private static final float SLIDER_CORNER_RADIUS = 2f;
    private static final float KNOB_CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float SLIDER_WIDTH = 60f;
    private static final float SLIDER_HEIGHT = 4f;
    private static final float SLIDER_KNOB_SIZE = 8f;
    private static final float SLIDER_PADDING = 5f;

    private final NumberSetting setting;
    private final Animation sliderAnimation;
    private boolean isDragging;
    private DecimalFormat decimalFormat;

    public NumberSliderButton(Vec2d position, Vec2d size, NumberSetting setting) {
        super(position, size, setting);
        this.setting = setting;
        this.sliderAnimation = new Animation(200f, false, Easing.LINEAR);
        this.isDragging = false;
        updateDecimalFormat();
        updateAnimationState();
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

    private void updateAnimationState() {
        double currentValue = setting.getValue().doubleValue();
        double minValue = setting.getMin().doubleValue();
        double maxValue = setting.getMax().doubleValue();
        double progress = (currentValue - minValue) / (maxValue - minValue);
        sliderAnimation.setState(progress >= 0.5);
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered2(mouseX, mouseY);

        if (isDragging) {
            updateSliderValue(mouseX);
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
        float sliderY = (float) (getPosition().y + (getSize().y - SLIDER_HEIGHT) / 2);

        // Calculate progress based on current value
        double currentValue = setting.getValue().doubleValue();
        double minValue = setting.getMin().doubleValue();
        double maxValue = setting.getMax().doubleValue();
        float progress = (float) ((currentValue - minValue) / (maxValue - minValue));

        // Draw slider background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                sliderX,
                sliderY,
                SLIDER_WIDTH,
                SLIDER_HEIGHT,
                SLIDER_CORNER_RADIUS,
                255,
                new Color(20, 20, 20)
        );

        // Draw filled portion of slider
        RenderUtil.drawRoundedRectShaderClientColor(
                context.getMatrices(),
                sliderX,
                sliderY,
                SLIDER_WIDTH * progress,
                SLIDER_HEIGHT,
                SLIDER_CORNER_RADIUS,
                255
        );

        // Draw slider knob
        float knobX = sliderX + (SLIDER_WIDTH * progress) - (SLIDER_KNOB_SIZE / 2);
        float knobY = sliderY + (SLIDER_HEIGHT / 2) - (SLIDER_KNOB_SIZE / 2);
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                knobX,
                knobY,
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

        // Draw current value with proper rounding
        String valueText = decimalFormat.format(roundToDecimalPlaces(setting.getValue().doubleValue()));
        float valueWidth = FontUtil.regular12.getStringWidth(valueText);
        FontUtil.regular12.drawString(
                context.getMatrices(),
                valueText,
                sliderX - valueWidth - 5,
                (float) getPosition().y + (getSize().y / 2) - (FontUtil.regular12.getFontHeight(valueText) / 2),
                new Color(150, 150, 150).getRGB()
        );
    }

    private double roundToDecimalPlaces(double value) {
        int decimalPlaces = setting.getDecimalPlaces().intValue();
        double factor = Math.pow(10, decimalPlaces);
        return Math.round(value * factor) / factor;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isSliderHovered(mouseX, mouseY)) {
            isDragging = true;
            updateSliderValue(mouseX);
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        isDragging = false;
    }

    private boolean isSliderHovered(double mouseX, double mouseY) {
        float sliderX = (float) (getPosition().x + getSize().x - SLIDER_WIDTH - SLIDER_PADDING);
        float sliderY = (float) (getPosition().y + (getSize().y - SLIDER_HEIGHT) / 2);
        return mouseX >= sliderX && mouseX <= sliderX + SLIDER_WIDTH &&
                mouseY >= sliderY - SLIDER_KNOB_SIZE && mouseY <= sliderY + SLIDER_HEIGHT + SLIDER_KNOB_SIZE;
    }

    private void updateSliderValue(double mouseX) {
        float sliderX = (float) (getPosition().x + getSize().x - SLIDER_WIDTH - SLIDER_PADDING);
        float relativeX = (float) (mouseX - sliderX);
        float progress = Math.max(0, Math.min(1, relativeX / SLIDER_WIDTH));

        double minValue = setting.getMin().doubleValue();
        double maxValue = setting.getMax().doubleValue();
        double value = minValue + (progress * (maxValue - minValue));

        // Round value according to decimal places
        value = roundToDecimalPlaces(value);

        setting.setValue(value);
        updateAnimationState();
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }
}