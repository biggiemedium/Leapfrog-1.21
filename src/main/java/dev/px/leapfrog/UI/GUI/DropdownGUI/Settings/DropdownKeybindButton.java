package dev.px.leapfrog.UI.GUI.DropdownGUI.Settings;

import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.client.Keyboard;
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

    private String getBindName(Bind bind) {
        if (bind == null || bind.getBind() == -1) {
            return "NONE";
        }
        return GLFW.glfwGetKeyName(bind.getBind(), GLFW.glfwGetKeyScancode(bind.getBind()));
    }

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
            setting.setValue(new Bind(keyCode));
            listening = false;
            listeningAnimation.setState(false);
        }
    }
}