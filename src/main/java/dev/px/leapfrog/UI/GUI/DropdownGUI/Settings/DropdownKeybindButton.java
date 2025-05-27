package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Util.ADT.Bind;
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
 * Button for keybind settings
 */
public class DropdownKeybindButton extends DropdownSettingButton<Bind> {

    private boolean listening;
    private Animation hoverAnimation;
    private Animation listeningAnimation;
    private static final float BIND_BOX_WIDTH = 50f;
    private static final float BIND_BOX_HEIGHT = 14f;
    private static final float CORNER_RADIUS = 3.0f;

    public DropdownKeybindButton(Vec2d position, Vec2d size, BindSetting setting) {
        super(position, size, setting);
        this.listening = false;
        this.hoverAnimation = new Animation(150, false, Easing.CUBIC_OUT);
        this.listeningAnimation = new Animation(200, false, Easing.CUBIC_OUT);
    }

    @Override
    protected void renderSetting(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        hoverAnimation.setState(hovered);
        listeningAnimation.setState(listening);

        float x = (float) getPosition().x;
        float y = (float) getPosition().y;
        float width = (float) getSize().x;
        float hoverProgress = (float) hoverAnimation.getAnimationFactor();
        float listeningProgress = (float) listeningAnimation.getAnimationFactor();

        float bindBoxX = x + width - BIND_BOX_WIDTH - NAME_PADDING;
        float bindBoxY = y + (SETTING_HEIGHT - BIND_BOX_HEIGHT) / 2;

        float nameMaxWidth = width - BIND_BOX_WIDTH - (NAME_PADDING * 3);
        String settingName = truncateName(vg, setting.getName(), nameMaxWidth);

        float nameY = y + SETTING_HEIGHT/2;
        renderSettingName(vg, settingName, x + NAME_PADDING, nameY);

        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.roundedRect(vg, bindBoxX, bindBoxY, BIND_BOX_WIDTH, BIND_BOX_HEIGHT, CORNER_RADIUS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor boxColor = NVGColor.calloc(stack);

            if (listening) {
                boxColor.r(0.35f + listeningProgress * 0.1f);
                boxColor.g(0.35f + listeningProgress * 0.1f);
                boxColor.b(0.4f + listeningProgress * 0.1f);
                boxColor.a(0.95f);
            } else {
                boxColor.r(0.22f + hoverProgress * 0.06f);
                boxColor.g(0.22f + hoverProgress * 0.06f);
                boxColor.b(0.24f + hoverProgress * 0.06f);
                boxColor.a(0.9f);
            }

            NanoVG.nvgFillColor(vg, boxColor);
        }

        NanoVGRenderer.fill(vg);

        String displayText = listening ? "..." : getBindName(setting.getValue());
        NanoVGRenderer.fontFace(vg, "regular_bold");
        NanoVGRenderer.fontSize(vg, 10);
        NanoVGRenderer.textAlign(vg, NanoVG.NVG_ALIGN_CENTER | NanoVG.NVG_ALIGN_MIDDLE);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor textColor = NVGColor.calloc(stack);

            if (listening) {
                textColor = ColorUtil.getNVGColor(ColorUtil.getClientColor(0, 230), stack);
            } else {
                textColor.r(0.9f);
                textColor.g(0.9f);
                textColor.b(0.9f);
                textColor.a(0.8f + hoverProgress * 0.2f);
            }

            NanoVG.nvgFillColor(vg, textColor);
        }

        float textX = bindBoxX + BIND_BOX_WIDTH / 2;
        float textY = bindBoxY + BIND_BOX_HEIGHT / 2;
        NanoVG.nvgText(vg, textX, textY, displayText);
    }

    /**
     * Converts a key bind to its display name
     *
     * @param bind The key binding to convert
     * @return String representation of the key binding
     */
    private String getBindName(Bind bind) {
        if (bind == null || bind.getBind() == -1) {
            return "NONE";
        }

        int keyCode = bind.getBind();

        switch(keyCode) {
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
        }

        String keyName = GLFW.glfwGetKeyName(keyCode, GLFW.glfwGetKeyScancode(keyCode));

        if (keyName == null) {
            if (keyCode >= GLFW.GLFW_KEY_F1 && keyCode <= GLFW.GLFW_KEY_F25) {
                return "F" + (keyCode - GLFW.GLFW_KEY_F1 + 1);
            }
            return "Key " + keyCode;
        }

        return keyName.toUpperCase();
    }

    /**
     * Truncates text to fit within a specific width
     *
     * @param vg NanoVG context
     * @param name Text to truncate
     * @param maxWidth Maximum width for the text
     * @return Truncated text if needed
     */
    private String truncateName(long vg, String name, float maxWidth) {
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, TEXT_SIZE);
        float[] bounds = NanoVGRenderer.textBounds(vg, 0, 0, name);
        float textWidth = bounds[2] - bounds[0];

        if (textWidth <= maxWidth) {
            return name;
        }

        int charCount = name.length();
        while (charCount > 0) {
            String trimmed = name.substring(0, charCount) + "...";
            float[] trimmedBounds = NanoVGRenderer.textBounds(vg, 0, 0, trimmed);
            float trimmedWidth = trimmedBounds[2] - trimmedBounds[0];

            if (trimmedWidth <= maxWidth) {
                return trimmed;
            }
            charCount--;
        }

        return "...";
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered) {
            listening = !listening;
            listeningAnimation.setState(listening);
        }
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        if (listening) {
            // Delete, Escape, or Backspace to unbind
            if (keyCode == GLFW.GLFW_KEY_DELETE ||
                    keyCode == GLFW.GLFW_KEY_ESCAPE ||
                    keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                setting.setValue(new Bind(-1)); // Set to NONE
                listening = false;
                listeningAnimation.setState(false);
                return;
            }

            // Check if key is already used by another module
            boolean keyInUse = false;
            for (Module module : Leapfrog.MODULE) {
                for (dev.px.leapfrog.Setting.Setting<?> s : module.getAllSettings()) {
                    if (s instanceof BindSetting && s != setting) {
                        BindSetting bindSetting = (BindSetting) s;
                        if (bindSetting.getValue() != null &&
                                bindSetting.getValue().getBind() == keyCode) {
                            keyInUse = true;
                            break;
                        }
                    }
                }
                if (keyInUse) break;
            }

            // Only set the key if it's not already in use
            if (!keyInUse) {
                setting.setValue(new Bind(keyCode));
            }

            listening = false;
            listeningAnimation.setState(false);
        }
    }
}