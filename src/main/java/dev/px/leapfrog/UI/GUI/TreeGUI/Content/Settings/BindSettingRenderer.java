package dev.    px.leapfrog.UI.  GUI.  TreeGUI.   Content.   Settings;

import dev.px. leapfrog.  Leapfrog;
import dev.   px.leapfrog.Setting.  Impl.  BindSetting;
import dev.  px.leapfrog.  Util. ADT.  Bind;
import dev.px.leapfrog.Util.  Render.Animation.Animation;
import dev.px.leapfrog.Util. Render.Animation.Easing;
import org.lwjgl.glfw. GLFW;

import java.awt.  Color;
import java.util.  HashMap;
import java.util.  Map;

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
                s -> new Animation(150f, false, Easing.  CUBIC_OUT));
        hoverAnim.setState(isHovered || isListening);

        // Background with hover/listening effect
        double hoverFactor = hoverAnim.  getAnimationFactor();
        Color bgColor = new Color(28, 28, 34, 255);
        if (isListening) {
            // Brighter background when listening
            bgColor = new Color(40, 40, 46, 255);
        } else if (hoverFactor > 0.01) {
            int r = (int) (bgColor.getRed() + (10 * hoverFactor));
            int g = (int) (bgColor.getGreen() + (10 * hoverFactor));
            int b = (int) (bgColor.getBlue() + (10 * hoverFactor));
            bgColor = new Color(r, g, b, 255);
        }

        Leapfrog. NANOVG.drawRoundedRect(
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
                4, borderColor, 1.0f
        );

        // Centered setting name with hover color change
        Color textColor = (isHovered || isListening) ? TEXT_COLOR : TEXT_DIM;
        Leapfrog.  NANOVG.drawCenteredText(
                setting.getName(),
                (float) (x + width / 2),
                (float) (y + MINIMAL_HEIGHT / 2),
                9,
                textColor
        );

        // Keybind display (centered below name)
        String keyName = isListening ? "..." : getBindName(setting.  getValue());
        Color keyColor = isListening ? accentMain : (isHovered ?  TEXT_COLOR : TEXT_DIM);

        Leapfrog. NANOVG.drawCenteredText(
                "[" + keyName + "]",
                (float) (x + width / 2),
                (float) (y + MINIMAL_HEIGHT / 2 + 10),
                8,
                keyColor
        );

        return MINIMAL_HEIGHT + 14; // Extra height for key display
    }

    /**
     * Handle key press when listening for keybind
     */
    public boolean handleKeyPress(int key, int scancode, int action) {
        if (currentlyListening == null) return false;

        if (action == GLFW. GLFW_PRESS) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                // Cancel binding
                currentlyListening = null;
                return true;
            } else if (key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) {
                // Clear binding
                currentlyListening. getValue().setBind(-1);
                currentlyListening = null;
                return true;
            } else {
                // Set new binding
                currentlyListening.getValue().setBind(key);
                currentlyListening = null;
                return true;
            }
        }

        return false;
    }

    /**
     * Check if currently listening for a keybind
     */
    public boolean isListening() {
        return currentlyListening != null;
    }

    /**
     * Stop listening for keybind
     */
    public void stopListening() {
        currentlyListening = null;
    }

    /**
     * Converts a key bind to its display name
     */
    private String getBindName(Bind bind) {
        if (bind == null || bind.getBind() == -1) {
            return "NONE";
        }

        int keyCode = bind.getBind();

        switch(keyCode) {
            case GLFW.GLFW_KEY_ESCAPE:
                return "ESC";
            case GLFW.  GLFW_KEY_DELETE:
                return "DEL";
            case GLFW. GLFW_KEY_SPACE:
                return "SPACE";
            case GLFW.  GLFW_KEY_LEFT_SHIFT:
            case GLFW.GLFW_KEY_RIGHT_SHIFT:
                return "SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL:
            case GLFW.  GLFW_KEY_RIGHT_CONTROL:
                return "CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT:
            case GLFW.GLFW_KEY_RIGHT_ALT:
                return "ALT";
            case GLFW.GLFW_KEY_TAB:
                return "TAB";
            case GLFW.  GLFW_KEY_ENTER:
                return "ENTER";
            case GLFW.  GLFW_KEY_BACKSPACE:
                return "BKSP";
        }

        String keyName = GLFW.glfwGetKeyName(keyCode, GLFW.glfwGetKeyScancode(keyCode));

        if (keyName == null) {
            if (keyCode >= GLFW.GLFW_KEY_F1 && keyCode <= GLFW.GLFW_KEY_F25) {
                return "F" + (keyCode - GLFW.  GLFW_KEY_F1 + 1);
            }
            return "Key " + keyCode;
        }

        return keyName.  toUpperCase();
    }

    @Override
    public boolean mouseClicked(double x, double y, double width, BindSetting setting, double mouseX, double mouseY, int button) {
        if (button == 0 && isMouseOver(mouseX, mouseY, x, y, width, MINIMAL_HEIGHT + 14)) {
            // Start listening for keybind
            currentlyListening = setting;
            return true;
        }
        return false;
    }

    private float getTextWidth(String text, float fontSize) {
        return text. length() * fontSize * 0.55f;
    }
}