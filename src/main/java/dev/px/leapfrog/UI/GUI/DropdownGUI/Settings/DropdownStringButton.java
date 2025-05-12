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
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.system.MemoryStack;

/**
 * String input button for dropdown settings with extended height
 */
public class DropdownStringButton extends DropdownSettingButton<String> {

    private boolean editing;
    private Animation hoverAnimation;
    private Animation editAnimation;

    private static final float CORNER_RADIUS = 3.0f;
    private static final int MAX_INPUT_LENGTH = 128;
    private static final float EXTENDED_HEIGHT = 28.0f; // Extended height for string settings
    private static final float TEXT_PADDING = 4f;

    private int cursorPosition;
    private float cursorBlinkTimer;
    private boolean cursorVisible;

    private int visibleStartIndex;

    /**
     * Creates a new string input button with extended height
     */
    public DropdownStringButton(Vec2d position, Vec2d size, StringSetting setting) {
        super(position, size, setting);
        this.editing = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);
        this.editAnimation = new Animation(150, false, Easing.CUBIC_OUT);
        this.cursorPosition = setting.getValue().length();
        this.cursorBlinkTimer = 0;
        this.cursorVisible = true;
        this.visibleStartIndex = 0;
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        cursorBlinkTimer += delta;
        if (cursorBlinkTimer > 530) {
            cursorBlinkTimer = 0;
            cursorVisible = !cursorVisible;
        }

        hoverAnimation.setState(hovered);
        editAnimation.setState(editing);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;

        // Label positioned at the top
        renderSettingLabel(vg, x, y);

        // Input field positioned below the label
        float inputY = y + 12; // Position input below the label
        float inputHeight = 14f; // Fixed input height
        float inputWidth = width - (NAME_PADDING * 2);
        float inputX = x + NAME_PADDING;

        renderInputBox(vg, inputX, inputY, inputWidth, inputHeight);
        renderInputText(vg, inputX, inputY, inputWidth, inputHeight);
    }

    /**
     * Renders the setting label at the top
     */
    private void renderSettingLabel(long vg, float x, float y) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, 10f);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.8f);
            textColor.g(0.8f);
            textColor.b(0.8f);
            textColor.a(0.9f);
            NanoVG.nvgFillColor(vg, textColor);
        }

        NanoVG.nvgText(vg, x + NAME_PADDING, y + 6, setting.getName());
    }

    /**
     * Renders the input box background
     */
    private void renderInputBox(long vg, float x, float y, float width, float height) {
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor bgColor = NVGColor.calloc(stack);

            if (editing) {
                bgColor.r(0.2f);
                bgColor.g(0.2f);
                bgColor.b(0.22f);
                bgColor.a(1.0f);
            } else if (hovered) {
                bgColor.r(0.18f);
                bgColor.g(0.18f);
                bgColor.b(0.19f);
                bgColor.a(0.95f);
            } else {
                bgColor.r(0.16f);
                bgColor.g(0.16f);
                bgColor.b(0.17f);
                bgColor.a(0.9f);
            }

            NanoVG.nvgFillColor(vg, bgColor);
        }

        NanoVGRenderer.fill(vg);

        if (editing) {
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, CORNER_RADIUS);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                NVGColor borderColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 180), stack);
                NanoVG.nvgStrokeWidth(vg, 0.8f);
                NanoVG.nvgStrokeColor(vg, borderColor);
            }

            NanoVG.nvgStroke(vg);
        }
    }

    /**
     * Renders the input text with proper scrolling
     */
    private void renderInputText(long vg, float x, float y, float width, float height) {
        String fullText = setting.getValue();

        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_LEFT | NanoVG.NVG_ALIGN_MIDDLE);

        float textPadding = 4f;
        float textAreaWidth = width - (textPadding * 2);

        if (editing) {
            ensureCursorVisible(vg, fullText, textAreaWidth);
        } else if (needsScrolling(vg, fullText, textAreaWidth)) {
            visibleStartIndex = 0;
        }

        String visibleText = getVisibleText(vg, fullText, textAreaWidth);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);
            textColor.r(0.9f);
            textColor.g(0.9f);
            textColor.b(0.9f);
            textColor.a(0.9f);
            NanoVG.nvgFillColor(vg, textColor);
        }

        float textX = x + textPadding;
        float textY = y + height/2;
        NanoVG.nvgText(vg, textX, textY, visibleText);

        if (visibleStartIndex > 0) {
            renderScrollIndicator(vg, x, y, height, true);
        }

        if (visibleStartIndex + visibleText.length() < fullText.length()) {
            renderScrollIndicator(vg, x + width, y, height, false);
        }

        if (editing && cursorVisible) {
            renderCursor(vg, textX, textY, height, visibleText);
        }
    }

    /**
     * Renders the text cursor
     */
    private void renderCursor(long vg, float textX, float textY, float height, String visibleText) {
        int relCursorPos = cursorPosition - visibleStartIndex;
        relCursorPos = Math.max(0, Math.min(relCursorPos, visibleText.length()));

        String textBeforeCursor = visibleText.substring(0, relCursorPos);
        float[] cursorBounds = NanoVGRenderer.textBounds(vg, 0, 0, textBeforeCursor);
        float cursorX = textX + (cursorBounds[2] - cursorBounds[0]);

        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgMoveTo(vg, cursorX, textY - height/2 + 3);
        NanoVG.nvgLineTo(vg, cursorX, textY + height/2 - 3);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor cursorColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 255), stack);
            NanoVG.nvgStrokeWidth(vg, 1.0f);
            NanoVG.nvgStrokeColor(vg, cursorColor);
        }

        NanoVG.nvgStroke(vg);
    }

    /**
     * Renders scroll indicators when text is truncated
     */
    private void renderScrollIndicator(long vg, float x, float y, float height, boolean isLeft) {
        float indicatorWidth = 6f;
        float gradientX = isLeft ? x : x - indicatorWidth;

        NanoVGRenderer.beginPath(vg);
        NanoVG.nvgRect(vg, gradientX, y, indicatorWidth, height);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor startColor = NVGColor.calloc(stack);
            NVGColor endColor = NVGColor.calloc(stack);

            if (isLeft) {
                startColor.r(0.16f).g(0.16f).b(0.17f).a(0.9f);
                endColor.r(0.16f).g(0.16f).b(0.17f).a(0.0f);
            } else {
                startColor.r(0.16f).g(0.16f).b(0.17f).a(0.0f);
                endColor.r(0.16f).g(0.16f).b(0.17f).a(0.9f);
            }

            NanoVG.nvgLinearGradient(vg,
                    gradientX, y,
                    gradientX + indicatorWidth, y,
                    startColor, endColor,
                    NVGPaint.calloc(stack));
        }

        NanoVG.nvgFill(vg);
    }

    /**
     * Ensures the cursor is visible in the input field
     */
    private void ensureCursorVisible(long vg, String fullText, float availableWidth) {
        if (fullText.isEmpty()) {
            visibleStartIndex = 0;
            return;
        }

        int safePos = Math.min(cursorPosition, fullText.length());

        if (safePos < visibleStartIndex) {
            visibleStartIndex = Math.max(0, safePos - 3);
            return;
        }

        String visibleText = fullText.substring(visibleStartIndex);
        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, visibleText);
        float textWidth = bounds[2] - bounds[0];

        if (textWidth <= availableWidth) {
            return;
        }

        int testPos = visibleStartIndex;
        String textToCursor = fullText.substring(testPos, safePos);

        while (true) {
            bounds = NanoVGRenderer.textBounds(vg, 0, 0, textToCursor);
            float cursorX = bounds[2] - bounds[0];

            if (cursorX > availableWidth) {
                testPos++;
                textToCursor = fullText.substring(testPos, safePos);
            } else {
                break;
            }

            if (testPos >= safePos - 1) {
                break;
            }
        }

        visibleStartIndex = testPos;
    }

    /**
     * Checks if text needs scrolling
     */
    private boolean needsScrolling(long vg, String text, float availableWidth) {
        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, text);
        return (bounds[2] - bounds[0]) > availableWidth;
    }

    /**
     * Gets the visible portion of text
     */
    private String getVisibleText(long vg, String fullText, float availableWidth) {
        if (fullText.isEmpty() || visibleStartIndex >= fullText.length()) {
            return "";
        }

        String candidate = fullText.substring(visibleStartIndex);
        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, candidate);

        if (bounds[2] - bounds[0] <= availableWidth) {
            return candidate;
        }

        int endIndex = visibleStartIndex + 1;
        while (endIndex <= fullText.length()) {
            String truncated = fullText.substring(visibleStartIndex, endIndex);
            bounds = NanoVGRenderer.textBounds(vg, 0, 0, truncated);

            if (bounds[2] - bounds[0] > availableWidth) {
                return fullText.substring(visibleStartIndex, endIndex - 1);
            }

            endIndex++;
        }

        return fullText.substring(visibleStartIndex);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (hovered && button == 0) {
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

    @Override
    public void onTyped(char character, int keyCode) {
        if (!editing) {
            return;
        }

        String currentValue = setting.getValue();

        if ((character >= 32 && character <= 126) || character == ' ') {
            if (currentValue.length() < MAX_INPUT_LENGTH) {
                String newValue = currentValue.substring(0, cursorPosition) +
                        character +
                        currentValue.substring(cursorPosition);
                setting.setValue(newValue);
                cursorPosition++;
                cursorBlinkTimer = 0;
                cursorVisible = true;
            }
        }
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        if (!editing) {
            return;
        }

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

    /**
     * Override to return extended height for string settings
     */
    @Override
    public Vec2d getSize() {
        Vec2d originalSize = super.getSize();
        return new Vec2d(originalSize.x, EXTENDED_HEIGHT);
    }
}