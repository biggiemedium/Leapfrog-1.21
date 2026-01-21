package dev.px.leapfrog.UI.GUI.TreeGUI.Content.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.StringSetting;

import java.awt.Color;

/**
 * Renderer for StringSetting - displays an editable text field
 */
public class StringSettingRenderer extends SettingRenderer<StringSetting> {

    private StringSetting focusedSetting = null;
    private String editBuffer = "";
    private int cursorPosition = 0;
    private long lastBlinkTime = 0;
    private boolean cursorVisible = true;

    private static final Color INPUT_BG = new Color(35, 35, 40, 255);
    private static final Color INPUT_BORDER = new Color(50, 50, 58, 255);
    private static final Color INPUT_BORDER_FOCUSED = new Color(70, 70, 80, 255);
    private static final Color CURSOR_COLOR = new Color(200, 200, 205, 255);

    // Adjusted heights to match other settings
    private static final double TOTAL_HEIGHT = 32;  // Total height of the setting
    private static final double INPUT_HEIGHT = 18;   // Height of the input field
    private static final double LABEL_OFFSET = 6;    // Top padding for label

    @Override
    public double render(double x, double y, double width, StringSetting setting, double mouseX, double mouseY) {
        if (setting.isHidden()) return 0;

        boolean isFocused = focusedSetting == setting;

        // Check if mouse is over the input field specifically
        double inputY = y + TOTAL_HEIGHT - INPUT_HEIGHT - 4;
        boolean isInputHovered = mouseX >= x + PADDING && mouseX <= x + width - PADDING &&
                mouseY >= inputY && mouseY <= inputY + INPUT_HEIGHT;

        boolean isHovered = isMouseOver(mouseX, mouseY, x, y, width, TOTAL_HEIGHT);

        // Background
        Color bgColor = isFocused ? new Color(38, 38, 43, 255) :
                isHovered ? new Color(32, 32, 37, 255) : SETTING_BG;
        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) TOTAL_HEIGHT, 4, bgColor);

        // Border
        Color borderColor = isFocused ? getAccentColor() :
                isHovered ? INPUT_BORDER_FOCUSED : SETTING_BORDER;
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) TOTAL_HEIGHT, 4, borderColor, 1.0f);

        // Setting name (label) at top
        Color textColor = (isHovered || isFocused) ? TEXT_COLOR : TEXT_DIM;
        Leapfrog.NANOVG.drawText(
                setting.getName(),
                (float) (x + PADDING),
                (float) (y + LABEL_OFFSET),
                "default",
                9,
                textColor
        );

        // Input field at bottom
        double inputX = x + PADDING;
        renderInputField(inputX, inputY, width - PADDING * 2, setting, isFocused, isInputHovered);

        return TOTAL_HEIGHT + 4; // Add small spacing
    }

    private void renderInputField(double x, double y, double width, StringSetting setting, boolean isFocused, boolean isHovered) {
        // Input background
        Color inputBg = isFocused ? new Color(40, 40, 45, 255) : INPUT_BG;
        Leapfrog.NANOVG.drawRoundedRect((float) x, (float) y, (float) width, (float) INPUT_HEIGHT, 3, inputBg);

        // Input border
        Color borderColor = isFocused ? getAccentColor() :
                isHovered ? INPUT_BORDER_FOCUSED : INPUT_BORDER;
        Leapfrog.NANOVG.drawRoundedRectOutline((float) x, (float) y, (float) width, (float) INPUT_HEIGHT, 3, borderColor, 1.0f);

        // Get display text
        String displayText = isFocused ? editBuffer : setting.getValue();
        if (displayText == null) displayText = "";

        // Text positioning (vertically centered in input)
        double textX = x + 6;
        double textY = y + INPUT_HEIGHT / 2 + 1;

        // Scissor to prevent text overflow
        Leapfrog.NANOVG.saveState();
        dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer.scissor(
                Leapfrog.NANOVG.getContext(),
                (float) (x + 2), (float) y,
                (float) (width - 4), (float) INPUT_HEIGHT
        );

        // Draw text or placeholder
        if (displayText.isEmpty() && !isFocused) {
            Leapfrog.NANOVG.drawText("Enter text.. .", (float) textX, (float) textY, "default", 8, TEXT_DIM);
        } else {
            Leapfrog.NANOVG.drawText(displayText, (float) textX, (float) textY, "default", 8, TEXT_COLOR);
        }

        // Draw cursor
        if (isFocused) {
            renderCursor(textX, textY, displayText);
        }

        Leapfrog.NANOVG.restoreState();
    }

    private void renderCursor(double textX, double textY, String text) {
        // Blink cursor
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastBlinkTime > 530) {
            cursorVisible = !cursorVisible;
            lastBlinkTime = currentTime;
        }

        if (!cursorVisible) return;

        // Calculate cursor position
        String textBeforeCursor = text.substring(0, Math.min(cursorPosition, text.length()));
        float textWidth = textBeforeCursor.length() * 8 * 0.55f;

        float cursorX = (float) (textX + textWidth);
        float cursorY = (float) (textY - 6);
        float cursorHeight = 10;

        Leapfrog.NANOVG.drawLine(cursorX, cursorY, cursorX, cursorY + cursorHeight, CURSOR_COLOR, 1.0f);
    }

    @Override
    public boolean mouseClicked(double x, double y, double width, StringSetting setting, double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        double inputY = y + TOTAL_HEIGHT - INPUT_HEIGHT - 4;
        boolean clickedOnInput = mouseX >= x + PADDING && mouseX <= x + width - PADDING &&
                mouseY >= inputY && mouseY <= inputY + INPUT_HEIGHT;

        if (clickedOnInput) {
            // Focus this setting
            focusedSetting = setting;
            editBuffer = setting.getValue() != null ? setting.getValue() : "";
            cursorPosition = editBuffer.length();
            cursorVisible = true;
            lastBlinkTime = System.currentTimeMillis();
            return true;
        } else if (focusedSetting == setting) {
            // Clicked outside - unfocus and save
            commitValue(setting);
            focusedSetting = null;
            return false;
        }

        return false;
    }

    /**
     * Handle keyboard input for focused string setting
     */
    public boolean charTyped(char character, int modifiers) {
        if (focusedSetting == null) return false;

        // Filter out control characters
        if (character < 32 || character == 127) return false;

        // Insert character at cursor position
        editBuffer = editBuffer.substring(0, cursorPosition) + character + editBuffer.substring(cursorPosition);
        cursorPosition++;
        resetCursorBlink();

        return true;
    }

    /**
     * Handle special keys (backspace, delete, arrows, etc.)
     */
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (focusedSetting == null) return false;

        // GLFW key codes
        final int GLFW_KEY_BACKSPACE = 259;
        final int GLFW_KEY_DELETE = 261;
        final int GLFW_KEY_LEFT = 263;
        final int GLFW_KEY_RIGHT = 262;
        final int GLFW_KEY_HOME = 268;
        final int GLFW_KEY_END = 269;
        final int GLFW_KEY_ENTER = 257;
        final int GLFW_KEY_ESCAPE = 256;

        switch (keyCode) {
            case GLFW_KEY_BACKSPACE:
                if (cursorPosition > 0) {
                    editBuffer = editBuffer.substring(0, cursorPosition - 1) + editBuffer.substring(cursorPosition);
                    cursorPosition--;
                    resetCursorBlink();
                }
                return true;

            case GLFW_KEY_DELETE:
                if (cursorPosition < editBuffer.length()) {
                    editBuffer = editBuffer.substring(0, cursorPosition) + editBuffer.substring(cursorPosition + 1);
                    resetCursorBlink();
                }
                return true;

            case GLFW_KEY_LEFT:
                if (cursorPosition > 0) {
                    cursorPosition--;
                    resetCursorBlink();
                }
                return true;

            case GLFW_KEY_RIGHT:
                if (cursorPosition < editBuffer.length()) {
                    cursorPosition++;
                    resetCursorBlink();
                }
                return true;

            case GLFW_KEY_HOME:
                cursorPosition = 0;
                resetCursorBlink();
                return true;

            case GLFW_KEY_END:
                cursorPosition = editBuffer.length();
                resetCursorBlink();
                return true;

            case GLFW_KEY_ENTER:
                commitValue(focusedSetting);
                focusedSetting = null;
                return true;

            case GLFW_KEY_ESCAPE:
                focusedSetting = null;
                return true;
        }

        return false;
    }

    private void commitValue(StringSetting setting) {
        if (setting != null && editBuffer != null) {
            setting.setValue(editBuffer);
        }
    }

    private void resetCursorBlink() {
        cursorVisible = true;
        lastBlinkTime = System.currentTimeMillis();
    }

    /**
     * Unfocus current setting (call when GUI closes or loses focus)
     */
    public void unfocus() {
        if (focusedSetting != null) {
            commitValue(focusedSetting);
            focusedSetting = null;
        }
    }
}