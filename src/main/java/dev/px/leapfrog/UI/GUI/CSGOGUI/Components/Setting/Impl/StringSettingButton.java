package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.StringSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public class StringSettingButton extends SettingButton<String> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float INPUT_BOX_WIDTH = 120f;
    private static final float INPUT_BOX_HEIGHT = 12f;
    private static final float INPUT_BOX_PADDING = 5f;

    private final StringSetting setting;
    private final Animation hoverAnimation;
    private boolean listening;
    private String currentInput;
    private int cursorPosition;

    public StringSettingButton(Vec2d position, Vec2d size, StringSetting setting) {
        super(position, size, setting);
        this.setting = setting;
        this.hoverAnimation = new Animation(200f, false, Easing.LINEAR);
        this.listening = false;
        this.currentInput = setting.getValue();
        this.cursorPosition = currentInput.length();
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        if (setting.getHideIf() != null && setting.getHideIf().getAsBoolean()) {
            return;
        }

        boolean isHovered = isHovered2(mouseX, mouseY);
        hoverAnimation.setState(isHovered || listening);

        if (isHovered || listening) {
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

        // Draw input box
        float inputBoxX = (float) (getPosition().x + getSize().x - INPUT_BOX_WIDTH - INPUT_BOX_PADDING);
        float inputBoxY = (float) (getPosition().y + (getSize().y - INPUT_BOX_HEIGHT) / 2);

        // Draw input box outline when listening
        if (listening) {
            RenderUtil.drawRoundedRectShaderClientColor(
                    context.getMatrices(),
                    inputBoxX - 1,
                    inputBoxY - 1,
                    INPUT_BOX_WIDTH + 2,
                    INPUT_BOX_HEIGHT + 2,
                    CORNER_RADIUS,
                    255
            );
        }

        // Draw input box background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                inputBoxX,
                inputBoxY,
                INPUT_BOX_WIDTH,
                INPUT_BOX_HEIGHT,
                CORNER_RADIUS,
                255,
                new Color(25, 25, 25)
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

        float textX = inputBoxX + TEXT_PADDING;
        float textY = inputBoxY + (INPUT_BOX_HEIGHT - FontUtil.regular12.getFontHeight(currentInput)) / 2;

        FontUtil.regular12.drawString(
                context.getMatrices(),
                currentInput,
                textX,
                textY,
                new Color(200, 200, 200).getRGB()
        );

        if (listening) {
            String textBeforeCursor = currentInput.substring(0, cursorPosition);
            float cursorX = textX + FontUtil.regular12.getStringWidth(textBeforeCursor);

            if (System.currentTimeMillis() % 1000 < 500) {
                RenderUtil.drawRoundedRectShader(
                        context.getMatrices(),
                        cursorX,
                        textY,
                        1,
                        FontUtil.regular12.getFontHeight(currentInput),
                        0,
                        255,
                        Color.WHITE
                );
            }
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (setting.getHideIf() != null && setting.getHideIf().getAsBoolean()) {
            return;
        }

        if (isInputBoxHovered(mouseX, mouseY)) {
            if (button == 0) {
                listening = !listening;
                if (listening) {
                    cursorPosition = currentInput.length();
                }
            }
        } else {
            if (listening) {
                setting.setValue(currentInput);
                listening = false;
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        if (!listening || (setting.getHideIf() != null && setting.getHideIf().getAsBoolean())) {
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            listening = false;
            currentInput = setting.getValue();
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_ENTER) {
            setting.setValue(currentInput);
            listening = false;
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (cursorPosition > 0) {
                currentInput = currentInput.substring(0, cursorPosition - 1) +
                        currentInput.substring(cursorPosition);
                cursorPosition--;
            }
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_DELETE) {
            if (cursorPosition < currentInput.length()) {
                currentInput = currentInput.substring(0, cursorPosition) +
                        currentInput.substring(cursorPosition + 1);
            }
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_LEFT) {
            if (cursorPosition > 0) {
                cursorPosition--;
            }
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_RIGHT) {
            if (cursorPosition < currentInput.length()) {
                cursorPosition++;
            }
            return;
        }

        if (keyCode == GLFW.GLFW_KEY_SPACE) {
            currentInput = currentInput.substring(0, cursorPosition) +
                    " " +
                    currentInput.substring(cursorPosition);
            cursorPosition++;
            return;
        }

        String character = GLFW.glfwGetKeyName(keyCode, scanCode);
        if (character != null && character.length() == 1) {
            // Apply shift modifier for uppercase letters
            if ((modifiers & GLFW.GLFW_MOD_SHIFT) != 0) {
                character = character.toUpperCase();
            }

            currentInput = currentInput.substring(0, cursorPosition) +
                    character +
                    currentInput.substring(cursorPosition);
            cursorPosition++;
        }
    }

    private boolean isInputBoxHovered(double mouseX, double mouseY) {
        float inputBoxX = (float) (getPosition().x + getSize().x - INPUT_BOX_WIDTH - INPUT_BOX_PADDING);
        float inputBoxY = (float) (getPosition().y + (getSize().y - INPUT_BOX_HEIGHT) / 2);
        return mouseX >= inputBoxX && mouseX <= inputBoxX + INPUT_BOX_WIDTH &&
                mouseY >= inputBoxY && mouseY <= inputBoxY + INPUT_BOX_HEIGHT;
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }

    public boolean isListening() {
        return listening;
    }

    public void setListening(boolean listening) {
        this.listening = listening;
    }
}