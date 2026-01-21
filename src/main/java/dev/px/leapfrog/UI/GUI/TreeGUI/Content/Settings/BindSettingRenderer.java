package dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal renderer for BindSetting (keybind buttons)
 */
public class BindSettingRenderer extends SettingRenderer<BindSetting> {

    private static final double MINIMAL_HEIGHT = 20;
    private final Map<BindSetting, Animation> hoverAnimations = new HashMap<>();
    private BindSetting currentlyListening = null;

    @Override
    public double render(double x, double y, double width, BindSetting setting, double mouseX, double mouseY) {
        Color accentMain = getAccentColor();
        boolean isHovered = isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT);
        boolean isListening = currentlyListening == setting;

        // Get or create hover animation
        Animation hoverAnim = hoverAnimations.computeIfAbsent(setting,
                s -> new Animation(150f, false, Easing.CUBIC_OUT));
        hoverAnim.setState(isHovered || isListening);

        // Background with hover/listening effect
        double hoverFactor = hoverAnim.getAnimationFactor();
        Color bgColor = new Color(28, 28, 34, 255);
        if (isListening) {
            bgColor = new Color(40, 40, 46, 255);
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

        // Border with hover glow or listening glow
        Color borderColor = new Color(45, 45, 52, 255);
        if (isListening) {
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
                4, borderColor, isListening ? 1.5f : 1.0f
        );

        // Setting name on the left - vertically centered using drawCenteredText
        Color textColor = (isHovered || isListening) ? TEXT_COLOR : TEXT_DIM;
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

        // Keybind display on the right - vertically centered
        String keyName = isListening ? "..." : getBindName(setting.getValue());
        Color keyColor = isListening ? accentMain : (isHovered ? TEXT_COLOR : TEXT_DIM);

        // Calculate width of the key text to position it properly on the right
        float keyTextWidth = Leapfrog.NANOVG.getTextWidth("[" + keyName + "]", 8);

        Leapfrog.NANOVG.saveState();
        NanoVG.nvgTextAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);
        Leapfrog.NANOVG.drawText(
                "[" + keyName + "]",
                (float) (x + width - keyTextWidth - 8),
                (float) (y + MINIMAL_HEIGHT / 2),
                "default",
                8,
                keyColor
        );
        Leapfrog.NANOVG.restoreState();

        return MINIMAL_HEIGHT + 4;
    }

    /**
     * Handle key press events
     */
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (currentlyListening == null) {
            return false;
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            // Cancel binding
            currentlyListening = null;
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
            // Clear binding
            currentlyListening.getValue().setBind(-1);
            currentlyListening = null;
            return true;
        } else {
            // Set new binding
            currentlyListening.getValue().setBind(keyCode);
            currentlyListening = null;
            return true;
        }
    }

    /**
     * Converts a key bind to its display name
     */
    private String getBindName(Bind bind) {
        if (bind == null || bind.getBind() == -1) {
            return "NONE";
        }

        int keyCode = bind.getBind();

        // Special keys
        switch (keyCode) {
            case GLFW.GLFW_KEY_ESCAPE:
                return "ESC";
            case GLFW.GLFW_KEY_DELETE:
                return "DEL";
            case GLFW.GLFW_KEY_SPACE:
                return "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT:
            case GLFW.GLFW_KEY_RIGHT_SHIFT:
                return "SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL:
            case GLFW.GLFW_KEY_RIGHT_CONTROL:
                return "CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT:
            case GLFW.GLFW_KEY_RIGHT_ALT:
                return "ALT";
            case GLFW.GLFW_KEY_TAB:
                return "TAB";
            case GLFW.GLFW_KEY_ENTER:
                return "ENTER";
            case GLFW.GLFW_KEY_BACKSPACE:
                return "BKSP";
            case GLFW.GLFW_KEY_CAPS_LOCK:
                return "CAPS";
            case GLFW.GLFW_KEY_LEFT_SUPER:
            case GLFW.GLFW_KEY_RIGHT_SUPER:
                return "SUPER";
        }

        // Get key name from GLFW
        String keyName = GLFW.glfwGetKeyName(keyCode, GLFW.glfwGetKeyScancode(keyCode));

        if (keyName == null) {
            // Function keys
            if (keyCode >= GLFW.GLFW_KEY_F1 && keyCode <= GLFW.GLFW_KEY_F25) {
                return "F" + (keyCode - GLFW.GLFW_KEY_F1 + 1);
            }
            return "KEY" + keyCode;
        }

        return keyName.toUpperCase();
    }

    @Override
    public boolean mouseClicked(double x, double y, double width, BindSetting setting, double mouseX, double mouseY, int button) {
        if (button == 0 && isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT)) {
            // Toggle listening state
            if (currentlyListening == setting) {
                currentlyListening = null;
            } else {
                currentlyListening = setting;
            }
            return true;
        }
        return false;
    }
}