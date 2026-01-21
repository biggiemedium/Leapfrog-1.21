package dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Renderer for NumberSetting (slider)
 */
public class NumberSettingRenderer extends SettingRenderer<NumberSetting> {

    private static final double MINIMAL_HEIGHT = 28;
    private static final double SLIDER_HEIGHT = 4;
    private static final double KNOB_SIZE = 10;
    private final Map<NumberSetting, Animation> hoverAnimations = new HashMap<>();
    private NumberSetting currentlyDragging = null;

    @Override
    public double render(double x, double y, double width, NumberSetting setting, double mouseX, double mouseY) {
        Color accentMain = getAccentColor();
        boolean isHovered = isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT);
        boolean isDragging = currentlyDragging == setting;

        // Get or create hover animation
        Animation hoverAnim = hoverAnimations.computeIfAbsent(setting,
                s -> new Animation(150f, false, Easing.CUBIC_OUT));
        hoverAnim.setState(isHovered || isDragging);

        // Background with hover effect
        double hoverFactor = hoverAnim.getAnimationFactor();
        Color bgColor = new Color(28, 28, 34, 255);
        if (isDragging) {
            bgColor = new Color(35, 35, 40, 255);
        } else if (hoverFactor > 0.01) {
            int r = (int) (bgColor.getRed() + (10 * hoverFactor));
            int g = (int) (bgColor.getGreen() + (10 * hoverFactor));
            int b = (int) (bgColor.getBlue() + (10 * hoverFactor));
            bgColor = new Color(r, g, b, 255);
        }

        Leapfrog.NANOVG.drawRoundedRect(
                (float) x, (float) y,
                (float) width, (float) MINIMAL_HEIGHT,
                4, bgColor
        );

        // Border with hover glow
        Color borderColor = new Color(45, 45, 52, 255);
        if (isDragging) {
            borderColor = accentMain;
        } else if (hoverFactor > 0.01) {
            int r = (int) (borderColor.getRed() + ((accentMain.getRed() - borderColor.getRed()) * hoverFactor * 0.3));
            int g = (int) (borderColor.getGreen() + ((accentMain.getGreen() - borderColor.getGreen()) * hoverFactor * 0.3));
            int b = (int) (borderColor.getBlue() + ((accentMain.getBlue() - borderColor.getBlue()) * hoverFactor * 0.3));
            borderColor = new Color(r, g, b, 255);
        }

        Leapfrog.NANOVG.drawRoundedRectOutline(
                (float) x, (float) y,
                (float) width, (float) MINIMAL_HEIGHT,
                4, borderColor, isDragging ? 1.5f : 1.0f
        );

        long vg = Leapfrog.NANOVG.getContext();

        // Setting name on top-left
        Color textColor = (isHovered || isDragging) ? TEXT_COLOR : TEXT_DIM;
        Leapfrog.NANOVG.saveState();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_TOP);
        Leapfrog.NANOVG.drawText(
                setting.getName(),
                (float) (x + 8),
                (float) (y + 6),
                "default",
                9,
                textColor
        );
        Leapfrog.NANOVG.restoreState();

        // Value display on top-right
        double value = setting.getValue().doubleValue();
        String valueText = formatValue(value, setting.getDecimalPlaces().intValue());

        Leapfrog.NANOVG.saveState();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_RIGHT | NanoVG.NVG_ALIGN_TOP);
        Leapfrog.NANOVG.drawText(
                valueText,
                (float) (x + width - 8),
                (float) (y + 6),
                "default",
                9,
                isHovered ? accentMain : TEXT_DIM
        );
        Leapfrog.NANOVG.restoreState();

        // Slider area at bottom (full width with padding)
        double sliderX = x + 8;
        double sliderWidth = width - 16;
        double sliderY = y + MINIMAL_HEIGHT - 10;

        // Calculate percentage
        double min = setting.getMin().doubleValue();
        double max = setting.getMax().doubleValue();
        double percentage = (value - min) / (max - min);

        // Slider background
        Color sliderBg = new Color(50, 50, 60, 255);
        Leapfrog.NANOVG.drawRoundedRect(
                (float) sliderX, (float) sliderY,
                (float) sliderWidth, (float) SLIDER_HEIGHT,
                2, sliderBg
        );

        // Slider fill
        double fillWidth = sliderWidth * percentage;
        if (fillWidth > 0) {
            Leapfrog.NANOVG.drawRoundedRect(
                    (float) sliderX, (float) sliderY,
                    (float) fillWidth, (float) SLIDER_HEIGHT,
                    2, accentMain
            );
        }

        // Slider knob
        double knobX = sliderX + (sliderWidth - KNOB_SIZE) * percentage;
        double knobY = sliderY + SLIDER_HEIGHT / 2 - KNOB_SIZE / 2;

        Color knobColor = isDragging ? accentMain : (isHovered ? new Color(200, 200, 200, 255) : new Color(180, 180, 180, 255));
        Leapfrog.NANOVG.drawCircle(
                (float) (knobX + KNOB_SIZE / 2),
                (float) (knobY + KNOB_SIZE / 2),
                (float) (KNOB_SIZE / 2),
                knobColor
        );

        return MINIMAL_HEIGHT + 4;
    }

    private String formatValue(double value, int decimalPlaces) {
        if (decimalPlaces == 0) {
            return String.valueOf((int) value);
        }
        return String.format("%." + decimalPlaces + "f", value);
    }

    @Override
    public boolean mouseClicked(double x, double y, double width, NumberSetting setting, double mouseX, double mouseY, int button) {
        if (button == 0 && isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT)) {
            currentlyDragging = setting;
            updateValue(x, width, setting, mouseX);
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double x, double y, double width, NumberSetting setting, double mouseX, double mouseY) {
        if (currentlyDragging == setting) {
            updateValue(x, width, setting, mouseX);
            return true;
        }
        return false;
    }

    public boolean mouseReleased(double x, double y, double width, NumberSetting setting, double mouseX, double mouseY, int button) {
        if (button == 0 && currentlyDragging == setting) {
            currentlyDragging = null;
            return true;
        }
        return false;
    }

    private void updateValue(double x, double width, NumberSetting setting, double mouseX) {
        double sliderX = x + 8;
        double sliderWidth = width - 16;

        // Calculate percentage based on mouse position
        double percentage = Math.max(0, Math.min(1, (mouseX - sliderX) / sliderWidth));

        // Calculate new value
        double min = setting.getMin().doubleValue();
        double max = setting.getMax().doubleValue();
        double range = max - min;
        double newValue = min + (range * percentage);

        // Apply decimal places
        int decimalPlaces = setting.getDecimalPlaces().intValue();
        if (decimalPlaces == 0) {
            newValue = Math.round(newValue);
        } else {
            double multiplier = Math.pow(10, decimalPlaces);
            newValue = Math.round(newValue * multiplier) / multiplier;
        }

        // Clamp and set
        newValue = Math.max(min, Math.min(max, newValue));

        if (setting.getValue() instanceof Integer) {
            setting.setValue((int) newValue);
        } else if (setting.getValue() instanceof Float) {
            setting.setValue((float) newValue);
        } else if (setting.getValue() instanceof Long) {
            setting.setValue((long) newValue);
        } else {
            setting.setValue(newValue);
        }
    }

    public boolean isDragging() {
        return currentlyDragging != null;
    }

    public NumberSetting getCurrentlyDragging() {
        return currentlyDragging;
    }

    public void stopDragging() {
        currentlyDragging = null;
    }
}