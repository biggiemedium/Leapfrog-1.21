package dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal renderer for BooleanSetting (toggle buttons)
 */
public class BooleanSettingRenderer extends SettingRenderer<BooleanSetting> {

    private static final double MINIMAL_HEIGHT = 20;
    private final Map<BooleanSetting, Animation> hoverAnimations = new HashMap<>();
    private final Map<BooleanSetting, Animation> toggleAnimations = new HashMap<>();

    @Override
    public double render(double x, double y, double width, BooleanSetting setting, double mouseX, double mouseY) {
        Color accentMain = getAccentColor();
        boolean isHovered = isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT);

        // Get or create hover animation
        Animation hoverAnim = hoverAnimations.computeIfAbsent(setting,
                s -> new Animation(150f, false, Easing.CUBIC_OUT));
        hoverAnim.setState(isHovered);

        // Get or create toggle animation
        Animation toggleAnim = toggleAnimations.computeIfAbsent(setting,
                s -> new Animation(200f, setting.getValue(), Easing.CUBIC_OUT));
        toggleAnim.setState(setting.getValue());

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
        if (hoverFactor > 0.01) {
            int r = (int) (borderColor.getRed() + ((accentMain.getRed() - borderColor.getRed()) * hoverFactor * 0.3));
            int g = (int) (borderColor.getGreen() + ((accentMain.getGreen() - borderColor.getGreen()) * hoverFactor * 0.3));
            int b = (int) (borderColor.getBlue() + ((accentMain.getBlue() - borderColor.getBlue()) * hoverFactor * 0.3));
            borderColor = new Color(r, g, b, 255);
        }

        Leapfrog.NANOVG.drawRoundedRectOutline(
                (float) x, (float) y,
                (float) width, (float) MINIMAL_HEIGHT,
                4, borderColor, 1.0f
        );

        // Setting name on the left - vertically centered
        Color textColor = isHovered ? TEXT_COLOR : TEXT_DIM;
        long vg = Leapfrog.NANOVG.getContext();

        // Save state and set alignment for left-aligned text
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

        // Animated toggle on the right - vertically centered
        double toggleX = x + width - 28 - 8;  // 8px padding from right
        double toggleY = y + MINIMAL_HEIGHT / 2 - 7;  // Centered (14px height / 2 = 7)
        renderAnimatedToggle(toggleX, toggleY, toggleAnim.getAnimationFactor(), isHovered);

        return MINIMAL_HEIGHT + 4;
    }

    private void renderAnimatedToggle(double x, double y, double toggleFactor, boolean hovered) {
        Color accentMain = getAccentColor();
        double buttonWidth = 28;
        double buttonHeight = 14;

        // Interpolate background color
        Color offColor = new Color(50, 50, 60, 255);
        if (hovered && toggleFactor < 0.5) {
            offColor = new Color(60, 60, 70, 255);
        }

        int r = (int) (offColor.getRed() + ((accentMain.getRed() - offColor.getRed()) * toggleFactor));
        int g = (int) (offColor.getGreen() + ((accentMain.getGreen() - offColor.getGreen()) * toggleFactor));
        int b = (int) (offColor.getBlue() + ((accentMain.getBlue() - offColor.getBlue()) * toggleFactor));
        Color bgColor = new Color(r, g, b, 255);

        Leapfrog.NANOVG.drawRoundedRect(
                (float) x, (float) y,
                (float) buttonWidth, (float) buttonHeight,
                7, bgColor
        );

        // Animated knob position
        double knobSize = 10;
        double knobX = x + 2 + ((buttonWidth - knobSize - 4) * toggleFactor);
        double knobY = y + 2;

        Leapfrog.NANOVG.drawRoundedRect(
                (float) knobX, (float) knobY,
                (float) knobSize, (float) knobSize,
                5, new Color(255, 255, 255, 255)
        );
    }

    @Override
    public boolean mouseClicked(double x, double y, double width, BooleanSetting setting, double mouseX, double mouseY, int button) {
        if (button == 0 && isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT)) {
            setting.setValue(!setting.getValue());
            return true;
        }
        return false;
    }
}