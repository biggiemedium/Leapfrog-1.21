package dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BoundNumberSetting;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Renderer for BoundNumberSetting (dual slider for min-max range)
 */
public class BoundNumberSettingRenderer extends SettingRenderer<BoundNumberSetting> {

    private static final double MINIMAL_HEIGHT = 28;
    private static final double SLIDER_HEIGHT = 4;
    private static final double KNOB_SIZE = 10;

    private final Map<BoundNumberSetting, Animation> hoverAnimations = new HashMap<>();
    private BoundNumberSetting currentlyDragging = null;
    private boolean draggingFirstKnob = false; // true = first value, false = second value

    @Override
    public double render(double x, double y, double width, BoundNumberSetting setting, double mouseX, double mouseY) {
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

        // Value display on top-right (showing range)
        double value1 = setting.getValue().doubleValue();
        double value2 = setting.getSecondValue().doubleValue();

        // Ensure value1 is always the smaller one for display
        double minVal = Math.min(value1, value2);
        double maxVal = Math.max(value1, value2);

        int decimalPlaces = setting.getDecimalPlaces().intValue();
        String valueText = formatValue(minVal, decimalPlaces) + " - " + formatValue(maxVal, decimalPlaces);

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

        // Calculate percentages
        double min = setting.getMin().doubleValue();
        double max = setting.getMax().doubleValue();
        double range = max - min;

        double percentage1 = (value1 - min) / range;
        double percentage2 = (value2 - min) / range;

        // Ensure percentage1 is left, percentage2 is right
        double leftPercentage = Math.min(percentage1, percentage2);
        double rightPercentage = Math.max(percentage1, percentage2);

        // Slider background (full track)
        Color sliderBg = new Color(50, 50, 60, 255);
        Leapfrog.NANOVG.drawRoundedRect(
                (float) sliderX, (float) sliderY,
                (float) sliderWidth, (float) SLIDER_HEIGHT,
                2, sliderBg
        );

        // Slider fill (between the two knobs)
        double fillStartX = sliderX + (sliderWidth * leftPercentage);
        double fillWidth = sliderWidth * (rightPercentage - leftPercentage);

        if (fillWidth > 0) {
            Leapfrog.NANOVG.drawRoundedRect(
                    (float) fillStartX, (float) sliderY,
                    (float) fillWidth, (float) SLIDER_HEIGHT,
                    2, accentMain
            );
        }

        // First slider knob
        double knob1X = sliderX + (sliderWidth - KNOB_SIZE) * percentage1;
        double knob1Y = sliderY + SLIDER_HEIGHT / 2 - KNOB_SIZE / 2;

        boolean isKnob1Hovered = isMouseOverKnob(mouseX, mouseY, knob1X, knob1Y);
        boolean isKnob1Dragging = isDragging && draggingFirstKnob;

        Color knob1Color = isKnob1Dragging ? accentMain :
                (isKnob1Hovered ? new Color(200, 200, 200, 255) : new Color(180, 180, 180, 255));

        Leapfrog.NANOVG.drawCircle(
                (float) (knob1X + KNOB_SIZE / 2),
                (float) (knob1Y + KNOB_SIZE / 2),
                (float) (KNOB_SIZE / 2),
                knob1Color
        );

        // Second slider knob
        double knob2X = sliderX + (sliderWidth - KNOB_SIZE) * percentage2;
        double knob2Y = sliderY + SLIDER_HEIGHT / 2 - KNOB_SIZE / 2;

        boolean isKnob2Hovered = isMouseOverKnob(mouseX, mouseY, knob2X, knob2Y);
        boolean isKnob2Dragging = isDragging && !draggingFirstKnob;

        Color knob2Color = isKnob2Dragging ? accentMain :
                (isKnob2Hovered ? new Color(200, 200, 200, 255) : new Color(180, 180, 180, 255));

        Leapfrog.NANOVG.drawCircle(
                (float) (knob2X + KNOB_SIZE / 2),
                (float) (knob2Y + KNOB_SIZE / 2),
                (float) (KNOB_SIZE / 2),
                knob2Color
        );

        return MINIMAL_HEIGHT + 4;
    }

    private String formatValue(double value, int decimalPlaces) {
        if (decimalPlaces == 0) {
            return String.valueOf((int) value);
        }
        return String.format("%." + decimalPlaces + "f", value);
    }

    private boolean isMouseOverKnob(double mouseX, double mouseY, double knobX, double knobY) {
        double centerX = knobX + KNOB_SIZE / 2;
        double centerY = knobY + KNOB_SIZE / 2;
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double distanceSquared = dx * dx + dy * dy;
        double radiusSquared = (KNOB_SIZE / 2 + 2) * (KNOB_SIZE / 2 + 2); // Add 2px for easier clicking
        return distanceSquared <= radiusSquared;
    }

    @Override
    public boolean mouseClicked(double x, double y, double width, BoundNumberSetting setting, double mouseX, double mouseY, int button) {
        if (button == 0 && isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT)) {
            // Calculate knob positions
            double sliderX = x + 8;
            double sliderWidth = width - 16;
            double sliderY = y + MINIMAL_HEIGHT - 10;

            double value1 = setting.getValue().doubleValue();
            double value2 = setting.getSecondValue().doubleValue();

            double min = setting.getMin().doubleValue();
            double max = setting.getMax().doubleValue();
            double range = max - min;

            double percentage1 = (value1 - min) / range;
            double percentage2 = (value2 - min) / range;

            double knob1X = sliderX + (sliderWidth - KNOB_SIZE) * percentage1;
            double knob1Y = sliderY + SLIDER_HEIGHT / 2 - KNOB_SIZE / 2;

            double knob2X = sliderX + (sliderWidth - KNOB_SIZE) * percentage2;
            double knob2Y = sliderY + SLIDER_HEIGHT / 2 - KNOB_SIZE / 2;

            // Check which knob is clicked (prioritize the one closer to mouse)
            boolean knob1Hit = isMouseOverKnob(mouseX, mouseY, knob1X, knob1Y);
            boolean knob2Hit = isMouseOverKnob(mouseX, mouseY, knob2X, knob2Y);

            if (knob1Hit && knob2Hit) {
                // Both knobs overlap - choose the closer one
                double dist1 = Math.abs(mouseX - (knob1X + KNOB_SIZE / 2));
                double dist2 = Math.abs(mouseX - (knob2X + KNOB_SIZE / 2));
                draggingFirstKnob = dist1 <= dist2;
            } else if (knob1Hit) {
                draggingFirstKnob = true;
            } else if (knob2Hit) {
                draggingFirstKnob = false;
            } else {
                // Clicked on track - determine which knob to move based on proximity
                double clickPercentage = Math.max(0, Math.min(1, (mouseX - sliderX) / sliderWidth));
                double dist1 = Math.abs(clickPercentage - percentage1);
                double dist2 = Math.abs(clickPercentage - percentage2);
                draggingFirstKnob = dist1 <= dist2;
            }

            currentlyDragging = setting;
            updateValue(x, width, setting, mouseX, draggingFirstKnob);
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double x, double y, double width, BoundNumberSetting setting, double mouseX, double mouseY) {
        if (currentlyDragging == setting) {
            updateValue(x, width, setting, mouseX, draggingFirstKnob);
            return true;
        }
        return false;
    }

    public boolean mouseReleased(double x, double y, double width, BoundNumberSetting setting, double mouseX, double mouseY, int button) {
        if (button == 0 && currentlyDragging == setting) {
            currentlyDragging = null;
            return true;
        }
        return false;
    }

    private void updateValue(double x, double width, BoundNumberSetting setting, double mouseX, boolean updateFirstValue) {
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

        // Clamp to min/max
        newValue = Math.max(min, Math.min(max, newValue));

        // Update the appropriate value
        if (updateFirstValue) {
            if (setting.getValue() instanceof Integer) {
                setting.setValue((int) newValue);
            } else if (setting.getValue() instanceof Float) {
                setting.setValue((float) newValue);
            } else if (setting.getValue() instanceof Long) {
                setting.setValue((long) newValue);
            } else {
                setting.setValue(newValue);
            }
        } else {
            if (setting.getSecondValue() instanceof Integer) {
                setting.setSecondValue((int) newValue);
            } else if (setting.getSecondValue() instanceof Float) {
                setting.setSecondValue((float) newValue);
            } else if (setting.getSecondValue() instanceof Long) {
                setting.setSecondValue((long) newValue);
            } else {
                setting.setSecondValue(newValue);
            }
        }
    }

    public boolean isDragging() {
        return currentlyDragging != null;
    }

    public BoundNumberSetting getCurrentlyDragging() {
        return currentlyDragging;
    }

    public void stopDragging() {
        currentlyDragging = null;
    }
}