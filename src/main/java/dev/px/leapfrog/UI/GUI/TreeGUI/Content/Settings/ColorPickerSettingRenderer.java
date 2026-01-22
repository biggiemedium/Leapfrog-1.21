package dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.ColorSetting;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Renderer for ColorSetting - displays a color picker button with inline expandable picker
 */
public class ColorPickerSettingRenderer extends SettingRenderer<ColorSetting> {

    private static final double MINIMAL_HEIGHT = 20;
    private static final double COLOR_PREVIEW_SIZE = 14;
    private static final double PICKER_HEIGHT = 140;

    private final Map<ColorSetting, Animation> hoverAnimations = new HashMap<>();
    private final Map<ColorSetting, Boolean> expandedStates = new HashMap<>();
    private final Map<ColorSetting, Animation> expandAnimations = new HashMap<>();

    // HSV dragging state
    private boolean draggingSatVal = false;
    private boolean draggingHue = false;
    private boolean draggingAlpha = false;
    private ColorSetting draggingSetting = null;

    @Override
    public double render(double x, double y, double width, ColorSetting setting, double mouseX, double mouseY) {
        Color accentMain = getAccentColor();
        boolean isExpanded = expandedStates.getOrDefault(setting, false);
        boolean isHeaderHovered = isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT);

        // Get or create expand animation
        Animation expandAnim = expandAnimations.computeIfAbsent(setting,
                s -> new Animation(200f, false, Easing.CUBIC_OUT));
        expandAnim.setState(isExpanded);

        // Get or create hover animation
        Animation hoverAnim = hoverAnimations.computeIfAbsent(setting,
                s -> new Animation(150f, false, Easing.CUBIC_OUT));
        hoverAnim.setState(isHeaderHovered);

        // Background with hover effect
        double hoverFactor = hoverAnim.getAnimationFactor();
        Color bgColor = new Color(28, 28, 34, 255);
        if (hoverFactor > 0.01) {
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
        if (isExpanded) {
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
                4, borderColor, isExpanded ? 1.5f : 1.0f
        );

        // Setting name on the left - vertically centered
        Color textColor = (isHeaderHovered || isExpanded) ? TEXT_COLOR : TEXT_DIM;
        long vg = Leapfrog.NANOVG.getContext();

        Leapfrog.NANOVG.saveState();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(
                setting.getName(),
                (float) (x + 8),
                (float) (y + MINIMAL_HEIGHT / 2),
                "default",
                9,
                textColor
        );
        Leapfrog.NANOVG.restoreState();

        // Color preview box on the right
        double previewX = x + width - COLOR_PREVIEW_SIZE - 8;
        double previewY = y + (MINIMAL_HEIGHT - COLOR_PREVIEW_SIZE) / 2;

        // Checkerboard background for transparency preview
        //renderCheckerboard(previewX, previewY, COLOR_PREVIEW_SIZE, COLOR_PREVIEW_SIZE); // yuck

        // Draw color preview
        Leapfrog.NANOVG.drawRoundedRect(
                (float) previewX,
                (float) previewY,
                (float) COLOR_PREVIEW_SIZE,
                (float) COLOR_PREVIEW_SIZE,
                3,
                setting.getValue()
        );

        // Border around preview
        Leapfrog.NANOVG.drawRoundedRectOutline(
                (float) previewX,
                (float) previewY,
                (float) COLOR_PREVIEW_SIZE,
                (float) COLOR_PREVIEW_SIZE,
                3,
                new Color(60, 60, 70, 255),
                1.0f);

        // Calculate total height with animation
        double expandFactor = expandAnim.getAnimationFactor();
        double totalHeight = MINIMAL_HEIGHT;

        if (expandFactor > 0.01) {
            double animatedPickerHeight = PICKER_HEIGHT * expandFactor;

            // Picker background
            double pickerY = y + MINIMAL_HEIGHT + 2;
            Color pickerBg = new Color(25, 25, 30, 255);

            Leapfrog.NANOVG.drawRoundedRect(
                    (float) x, (float) pickerY,
                    (float) width, (float) animatedPickerHeight,
                    4, pickerBg
            );

            Leapfrog.NANOVG.drawRoundedRectOutline(
                    (float) x, (float) pickerY,
                    (float) width, (float) animatedPickerHeight,
                    4, new Color(45, 45, 52, 255), 1.0f
            );

            // Render picker content with fade-in effect
            if (expandFactor > 0.3) {
                double pickerAlpha = Math.min(1.0, (expandFactor - 0.3) / 0.7);
                renderColorPickerContent(x, pickerY, width, setting, mouseX, mouseY, pickerAlpha);
            }

            totalHeight += animatedPickerHeight + 2;
        }

        return totalHeight + 4;
    }

    private void renderCheckerboard(double x, double y, double width, double height) {
        int checkSize = 4;
        Color light = new Color(80, 80, 80, 255);
        Color dark = new Color(50, 50, 50, 255);

        for (int row = 0; row < Math.ceil(height / checkSize); row++) {
            for (int col = 0; col < Math.ceil(width / checkSize); col++) {
                Color color = ((row + col) % 2 == 0) ? light : dark;
                Leapfrog.NANOVG.drawRect(
                        (float) (x + col * checkSize),
                        (float) (y + row * checkSize),
                        (float) checkSize,
                        (float) checkSize,
                        color
                );
            }
        }
    }

    private void renderColorPickerContent(double x, double y, double width, ColorSetting setting,
                                          double mouseX, double mouseY, double alpha) {
        Color currentColor = setting.getValue();
        float[] hsv = rgbToHsv(currentColor);
        long vg = Leapfrog.NANOVG.getContext();

        double padding = 10;
        double currentY = y + padding;
        double contentWidth = width - padding * 2;

        // Saturation/Value picker (square)
        double svHeight = 75;
        renderSatValPicker(x + padding, currentY, contentWidth, svHeight, hsv[0], hsv[1], hsv[2], alpha);
        currentY += svHeight + 6;

        // Hue slider
        double sliderHeight = 10;
        renderHueSlider(x + padding, currentY, contentWidth, sliderHeight, hsv[0], alpha);
        currentY += sliderHeight + 6;

        // Alpha slider
        renderAlphaSlider(x + padding, currentY, contentWidth, sliderHeight, currentColor, alpha);
        currentY += sliderHeight + 8;

        // Hex input display
        String hexText = String.format("#%02X%02X%02X%02X",
                currentColor.getRed(),
                currentColor.getGreen(),
                currentColor.getBlue(),
                currentColor.getAlpha()
        );

        Color hexColor = new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int) (255 * alpha));
        Leapfrog.NANOVG.saveState();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(
                hexText,
                (float) (x + width / 2),
                (float) currentY,
                "default",
                9,
                hexColor
        );
        Leapfrog.NANOVG.restoreState();
    }

    private void renderSatValPicker(double x, double y, double width, double height, float hue, float sat, float val, double alpha) {
        long vg = NanoVGRenderer.getContext();

        // Create hue color
        Color hueColor = Color.getHSBColor(hue, 1.0f, 1.0f);
        Color white = new Color(255, 255, 255, (int) (255 * alpha));
        Color hueWithAlpha = new Color(hueColor.getRed(), hueColor.getGreen(), hueColor.getBlue(), (int) (255 * alpha));

        // Horizontal gradient:  white to hue color
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.rect(vg, (float) x, (float) y, (float) width, (float) height);
        NanoVGRenderer.linearGradient(vg, (float) x, (float) y, (float) (x + width), (float) y, white, hueWithAlpha);
        NanoVGRenderer.fill(vg);

        // Vertical gradient: transparent to black (for darkening)
        Color transparent = new Color(0, 0, 0, 0);
        Color black = new Color(0, 0, 0, (int) (255 * alpha));

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.rect(vg, (float) x, (float) y, (float) width, (float) height);
        NanoVGRenderer.linearGradient(vg, (float) x, (float) y, (float) x, (float) (y + height), transparent, black);
        NanoVGRenderer.fill(vg);

        // Border
        Color borderColor = new Color(60, 60, 70, (int) (255 * alpha));
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) height, 3, borderColor, 1.0f);

        // Cursor
        double cursorX = x + (sat * width);
        double cursorY = y + ((1.0f - val) * height);
        Color cursorWhite = new Color(255, 255, 255, (int) (255 * alpha));
        Color cursorBlack = new Color(0, 0, 0, (int) (255 * alpha));
        Leapfrog.NANOVG.drawCircleOutline((float) cursorX, (float) cursorY, 4, cursorWhite, 2.0f);
        Leapfrog.NANOVG.drawCircleOutline((float) cursorX, (float) cursorY, 5, cursorBlack, 1.0f);
    }

    private void renderHueSlider(double x, double y, double width, double height, float hue, double alpha) {
        long vg = NanoVGRenderer.getContext();

        // Draw hue gradient (rainbow) using segments
        int segments = 6;
        float segmentWidth = (float) (width / segments);

        for (int i = 0; i < segments; i++) {
            float h1 = (float) i / segments;
            float h2 = (float) (i + 1) / segments;
            Color c1Base = Color.getHSBColor(h1, 1.0f, 1.0f);
            Color c2Base = Color.getHSBColor(h2, 1.0f, 1.0f);
            Color c1 = new Color(c1Base.getRed(), c1Base.getGreen(), c1Base.getBlue(), (int) (255 * alpha));
            Color c2 = new Color(c2Base.getRed(), c2Base.getGreen(), c2Base.getBlue(), (int) (255 * alpha));

            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.rect(vg, (float) (x + i * segmentWidth), (float) y, segmentWidth, (float) height);
            NanoVGRenderer.linearGradient(vg,
                    (float) (x + i * segmentWidth), (float) y,
                    (float) (x + (i + 1) * segmentWidth), (float) y,
                    c1, c2);
            NanoVGRenderer.fill(vg);
        }

        // Border
        Color borderColor = new Color(60, 60, 70, (int) (255 * alpha));
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) height, 3, borderColor, 1.0f);

        // Cursor
        double cursorX = x + (hue * width);
        Color cursorColor = new Color(255, 255, 255, (int) (255 * alpha));
        Leapfrog.NANOVG.drawLine((float) cursorX, (float) y, (float) cursorX, (float) (y + height), cursorColor, 2.0f);
    }

    private void renderAlphaSlider(double x, double y, double width, double height, Color color, double alpha) {
        long vg = NanoVGRenderer.getContext();

        // Checkerboard background
        renderCheckerboard(x, y, width, height);

        // Alpha gradient
        Color transparentColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
        Color solidColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (255 * alpha));

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.rect(vg, (float) x, (float) y, (float) width, (float) height);
        NanoVGRenderer.linearGradient(vg,
                (float) x, (float) y,
                (float) (x + width), (float) y,
                transparentColor, solidColor);
        NanoVGRenderer.fill(vg);

        // Border
        Color borderColor = new Color(60, 60, 70, (int) (255 * alpha));
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) height, 3, borderColor, 1.0f);

        // Cursor
        double cursorX = x + ((color.getAlpha() / 255.0) * width);
        Color cursorColor = new Color(255, 255, 255, (int) (255 * alpha));
        Leapfrog.NANOVG.drawLine((float) cursorX, (float) y, (float) cursorX, (float) (y + height), cursorColor, 2.0f);
    }

    @Override
    public boolean mouseClicked(double x, double y, double width, ColorSetting setting, double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        boolean isExpanded = expandedStates.getOrDefault(setting, false);

        // Check header click
        if (isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT)) {
            expandedStates.put(setting, !isExpanded);
            return true;
        }

        // Check picker interaction if expanded
        if (isExpanded) {
            return handlePickerClick(x, y, width, setting, mouseX, mouseY);
        }

        return false;
    }

    private boolean handlePickerClick(double x, double y, double width, ColorSetting setting, double mouseX, double mouseY) {
        double padding = 10;
        double pickerY = y + MINIMAL_HEIGHT + 2;
        double currentY = pickerY + padding;
        double contentWidth = width - padding * 2;

        // Sat/Val picker
        double svHeight = 75;
        if (isMouseOver(mouseX, mouseY, x + padding, currentY, contentWidth, svHeight)) {
            draggingSatVal = true;
            draggingSetting = setting;
            updateSatVal(x, y, width, setting, mouseX, mouseY);
            return true;
        }
        currentY += svHeight + 6;

        // Hue slider
        double sliderHeight = 10;
        if (isMouseOver(mouseX, mouseY, x + padding, currentY, contentWidth, sliderHeight)) {
            draggingHue = true;
            draggingSetting = setting;
            updateHue(x, y, width, setting, mouseX);
            return true;
        }
        currentY += sliderHeight + 6;

        // Alpha slider
        if (isMouseOver(mouseX, mouseY, x + padding, currentY, contentWidth, sliderHeight)) {
            draggingAlpha = true;
            draggingSetting = setting;
            updateAlpha(x, y, width, setting, mouseX);
            return true;
        }

        return false;
    }

    public boolean mouseDragged(double x, double y, double width, ColorSetting setting, double mouseX, double mouseY) {
        if (draggingSetting != setting) return false;

        if (draggingSatVal) {
            updateSatVal(x, y, width, setting, mouseX, mouseY);
            return true;
        }
        if (draggingHue) {
            updateHue(x, y, width, setting, mouseX);
            return true;
        }
        if (draggingAlpha) {
            updateAlpha(x, y, width, setting, mouseX);
            return true;
        }
        return false;
    }

    public boolean mouseReleased(int button) {
        if (button == 0) {
            draggingSatVal = false;
            draggingHue = false;
            draggingAlpha = false;
            draggingSetting = null;
            return true;
        }
        return false;
    }

    private void updateSatVal(double x, double y, double width, ColorSetting setting, double mouseX, double mouseY) {
        double padding = 10;
        double svHeight = 75;
        double svX = x + padding;
        double svY = y + MINIMAL_HEIGHT + 2 + padding;
        double svWidth = width - padding * 2;

        float sat = (float) Math.max(0, Math.min(1, (mouseX - svX) / svWidth));
        float val = (float) Math.max(0, Math.min(1, 1.0 - ((mouseY - svY) / svHeight)));

        Color current = setting.getValue();
        float[] hsv = rgbToHsv(current);
        Color newColor = Color.getHSBColor(hsv[0], sat, val);
        setting.setValue(new Color(newColor.getRed(), newColor.getGreen(), newColor.getBlue(), current.getAlpha()));
    }

    private void updateHue(double x, double y, double width, ColorSetting setting, double mouseX) {
        double padding = 10;
        double hueX = x + padding;
        double hueWidth = width - padding * 2;

        float hue = (float) Math.max(0, Math.min(1, (mouseX - hueX) / hueWidth));

        Color current = setting.getValue();
        float[] hsv = rgbToHsv(current);
        Color newColor = Color.getHSBColor(hue, hsv[1], hsv[2]);
        setting.setValue(new Color(newColor.getRed(), newColor.getGreen(), newColor.getBlue(), current.getAlpha()));
    }

    private void updateAlpha(double x, double y, double width, ColorSetting setting, double mouseX) {
        double padding = 10;
        double alphaX = x + padding;
        double alphaWidth = width - padding * 2;

        float alphaPercent = (float) Math.max(0, Math.min(1, (mouseX - alphaX) / alphaWidth));
        int alpha = (int) (alphaPercent * 255);

        Color current = setting.getValue();
        setting.setValue(new Color(current.getRed(), current.getGreen(), current.getBlue(), alpha));
    }

    private float[] rgbToHsv(Color color) {
        float[] hsv = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsv);
        return hsv;
    }

    public boolean isDragging() {
        return draggingSatVal || draggingHue || draggingAlpha;
    }

    public boolean isExpanded(ColorSetting setting) {
        return expandedStates.getOrDefault(setting, false);
    }
}