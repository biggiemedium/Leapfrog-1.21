package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.StringSetting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

/**
 * Button for string input settings
 */
public class DropdownStringButton extends DropdownSettingButton<String> {

    private boolean editing;
    private Animation hoverAnimation;
    private Animation editAnimation;
    private static final float INPUT_BOX_HEIGHT = 14f;
    private static final float CORNER_RADIUS = 3.0f;
    private static final int MAX_INPUT_LENGTH = 32;

    private int cursorPosition;
    private float cursorBlinkTimer;
    private boolean cursorVisible;

    public DropdownStringButton(Vec2d position, Vec2d size, StringSetting setting) {
        super(position, size, setting);
        this.editing = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);
        this.editAnimation = new Animation(200, false, Easing.CUBIC_OUT);
        this.cursorPosition = setting.getValue().length();
        this.cursorBlinkTimer = 0;
        this.cursorVisible = true;
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        cursorBlinkTimer += delta;
        if (cursorBlinkTimer > 500) {
            cursorBlinkTimer = 0;
            cursorVisible = !cursorVisible;
        }

        hoverAnimation.setState(hovered);
        editAnimation.setState(editing);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float hoverProgress = (float) hoverAnimation.getAnimationFactor();
        float editProgress = (float) editAnimation.getAnimationFactor();

        float inputBoxWidth = width - (NAME_PADDING * 2);
        float inputBoxX = x + NAME_PADDING;
        float inputBoxY = y + (SETTING_HEIGHT - INPUT_BOX_HEIGHT) / 2;

        String settingName = setting.getName();

        float nameY = y - 2; // Position above the input box
        renderSettingName(vg, settingName, x + NAME_PADDING, nameY);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, inputBoxX, inputBoxY, inputBoxWidth, INPUT_BOX_HEIGHT, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor boxColor = NVGColor.calloc(stack);

            if (editing) {
                boxColor.r(0.25f + editProgress * 0.1f);
                boxColor.g(0.25f + editProgress * 0.1f);
                boxColor.b(0.3f + editProgress * 0.1f);
                boxColor.a(0.95f);
            } else {
                boxColor.r(0.18f + hoverProgress * 0.06f);
                boxColor.g(0.18f + hoverProgress * 0.06f);
                boxColor.b(0.2f + hoverProgress * 0.06f);
                boxColor.a(0.9f);
            }

            NanoVG.nvgFillColor(vg, boxColor);
        }

        NanoVGRenderer.fill(vg);

        String displayText = setting.getValue();

        // Check if text is too wide for the box
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);
        float textWidth = getTextWidth(vg, displayText);
        float boxInnerWidth = inputBoxWidth - (NAME_PADDING * 1.5f);

        if (textWidth > boxInnerWidth) {
            int visibleChars = 0;
            float cursorOffset = 0;

            for (int i = displayText.length(); i > 0; i--) {
                String substr = displayText.substring(0, i);
                float subWidth = getTextWidth(vg, substr);

                if (subWidth <= boxInnerWidth) {
                    visibleChars = i;
                    break;
                }
            }

            // If cursor is beyond visible chars, scroll text
            if (cursorPosition > visibleChars) {
                int startPos = Math.max(0, cursorPosition - visibleChars);
                displayText = displayText.substring(startPos);
                cursorOffset = -getTextWidth(vg, displayText.substring(0, displayText.length() - (cursorPosition - startPos)));
            } else {
                displayText = displayText.substring(0, visibleChars);
            }
        }

        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.9f);
            textColor.g(0.9f);
            textColor.b(0.9f);
            textColor.a(0.9f);

            NanoVG.nvgFillColor(vg, textColor);
        }

        float textX = inputBoxX + NAME_PADDING * 0.75f;
        float textY = inputBoxY + INPUT_BOX_HEIGHT/2;
        NanoVG.nvgText(vg, textX, textY, displayText);

        if (editing && cursorVisible) {
            float cursorX = textX + getTextWidth(vg, displayText.substring(0, Math.min(cursorPosition, displayText.length())));

            NanoVGRenderer.beginPath(vg);
            NanoVG.nvgMoveTo(vg, cursorX, inputBoxY + 3);
            NanoVG.nvgLineTo(vg, cursorX, inputBoxY + INPUT_BOX_HEIGHT - 3);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor cursorColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
                NanoVG.nvgStrokeWidth(vg, 1.0f);
                NanoVG.nvgStrokeColor(vg, cursorColor);
            }

            NanoVG.nvgStroke(vg);
        }
    }

    private float getTextWidth(long vg, String text) {
        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, text);
        return bounds[2] - bounds[0];
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered) {
            editing = !editing;
            editAnimation.setState(editing);
            if (editing) {
                cursorPosition = setting.getValue().length();
                cursorBlinkTimer = 0;
                cursorVisible = true;
            }
        } else if (button == 0 && editing) {
            editing = false;
            editAnimation.setState(false);
        }
    }



    public void onTyped(char character, int keyCode) {
        if (!editing) return;

        String currentValue = setting.getValue();

        if (character >= 32 && character <= 126 && currentValue.length() < MAX_INPUT_LENGTH) {
            // Printable ASCII characters
            String newValue = currentValue.substring(0, cursorPosition) +
                    character +
                    currentValue.substring(cursorPosition);
            setting.setValue(newValue);
            cursorPosition++;
            cursorBlinkTimer = 0;
            cursorVisible = true;
        }
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        if (!editing) return;

        String currentValue = setting.getValue();

        switch (keyCode) {
            case GLFW.GLFW_KEY_BACKSPACE:
                if (cursorPosition > 0) {
                    String newValue = currentValue.substring(0, cursorPosition - 1) +
                            currentValue.substring(cursorPosition);
                    setting.setValue(newValue);
                    cursorPosition--;
                    cursorBlinkTimer = 0;
                    cursorVisible = true;
                }
                break;

            case GLFW.GLFW_KEY_DELETE:
                if (cursorPosition < currentValue.length()) {
                    String newValue = currentValue.substring(0, cursorPosition) +
                            currentValue.substring(cursorPosition + 1);
                    setting.setValue(newValue);
                    cursorBlinkTimer = 0;
                    cursorVisible = true;
                }
                break;

            case GLFW.GLFW_KEY_LEFT:
                if (cursorPosition > 0) {
                    cursorPosition--;
                    cursorBlinkTimer = 0;
                    cursorVisible = true;
                }
                break;

            case GLFW.GLFW_KEY_RIGHT:
                if (cursorPosition < currentValue.length()) {
                    cursorPosition++;
                    cursorBlinkTimer = 0;
                    cursorVisible = true;
                }
                break;

            case GLFW.GLFW_KEY_HOME:
                cursorPosition = 0;
                cursorBlinkTimer = 0;
                cursorVisible = true;
                break;

            case GLFW.GLFW_KEY_END:
                cursorPosition = currentValue.length();
                cursorBlinkTimer = 0;
                cursorVisible = true;
                break;

            case GLFW.GLFW_KEY_ENTER:
            case GLFW.GLFW_KEY_ESCAPE:
                editing = false;
                editAnimation.setState(false);
                break;
        }
    }
}