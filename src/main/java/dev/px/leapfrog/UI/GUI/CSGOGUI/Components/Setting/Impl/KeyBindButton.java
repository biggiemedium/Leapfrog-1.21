package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BindSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.ADT.Bind;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public class KeyBindButton extends SettingButton<Bind> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float BIND_BOX_WIDTH = 60f;
    private static final float BIND_BOX_HEIGHT = 12f;
    private static final float BIND_BOX_PADDING = 5f;

    private final BindSetting setting;
    private final Animation hoverAnimation;
    private boolean listening;

    public KeyBindButton(Vec2d position, Vec2d size, BindSetting setting) {
        super(position, size, setting);
        this.setting = setting;
        this.hoverAnimation = new Animation(200f, false, Easing.LINEAR);
        this.listening = false;
    }


    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered2(mouseX, mouseY);
        hoverAnimation.setState(isHovered || listening);

        // Draw hover effect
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

        // Draw base background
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

        // Draw bind box
        float bindBoxX = (float) (getPosition().x + getSize().x - BIND_BOX_WIDTH - BIND_BOX_PADDING);
        float bindBoxY = (float) (getPosition().y + (getSize().y - BIND_BOX_HEIGHT) / 2);

        // Draw client color background if listening
        if (listening) {
            // Draw client colored outline
            RenderUtil.drawRoundedRectShaderClientColor(
                    context.getMatrices(),
                    bindBoxX - 1,
                    bindBoxY - 1,
                    BIND_BOX_WIDTH + 2,
                    BIND_BOX_HEIGHT + 2,
                    CORNER_RADIUS,
                    255
            );

            // Draw client color background
            RenderUtil.drawRoundedRectShaderClientColor(
                    context.getMatrices(),
                    bindBoxX,
                    bindBoxY,
                    BIND_BOX_WIDTH,
                    BIND_BOX_HEIGHT,
                    CORNER_RADIUS,
                    255
            );
        }

        // Draw bind box background
        RenderUtil.drawRoundedRectShader(
                context.getMatrices(),
                bindBoxX,
                bindBoxY,
                BIND_BOX_WIDTH,
                BIND_BOX_HEIGHT,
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

        // Draw current bind
        String bindText = listening ? "Listening..." : getBindName(setting.getValue());
        float bindTextWidth = FontUtil.regular12.getStringWidth("Noneya");
        float bindTextX = bindBoxX + (BIND_BOX_WIDTH - bindTextWidth) / 2;
        float bindTextY = bindBoxY + (BIND_BOX_HEIGHT - FontUtil.regular12.getFontHeight(bindText)) / 2;

        FontUtil.regular12.drawString(
                context.getMatrices(),
                bindText,
                bindTextX,
                bindTextY,
                new Color(200, 200, 200).getRGB()
        );
    }

    private String getBindName(Bind bind) {
        if (bind == null || bind.getBind() == -1) {
            return "NONE";
        }
        return GLFW.glfwGetKeyName(bind.getBind(), GLFW.glfwGetKeyScancode(bind.getBind()));
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isBindBoxHovered(mouseX, mouseY)) {
            if (button == 0) {
                listening = !listening;
            } else if (button == 1 && !listening) {
                setting.setValue(new Bind(-1));
            }
        } else if (listening) {
            listening = false;
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // No specific release handling needed
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        this.keyPressed(keyCode);
    }

    public void keyPressed(int keyCode) {
        boolean isBinded = Leapfrog.MODULE.getAllModules()
                .stream()
                .anyMatch(mod -> mod.getKeybind().getValue().getBind() == keyCode);
        if (listening) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || isBinded) {
                listening = false;
            } else if(keyCode == GLFW.GLFW_KEY_DELETE)  {
                setting.setValue(new Bind(-1));
                listening = false;
            } else {
                setting.setValue(new Bind(keyCode));
                listening = false;
            }
        }
    }

    private boolean isBindBoxHovered(double mouseX, double mouseY) {
        float bindBoxX = (float) (getPosition().x + getSize().x - BIND_BOX_WIDTH - BIND_BOX_PADDING);
        float bindBoxY = (float) (getPosition().y + (getSize().y - BIND_BOX_HEIGHT) / 2);
        return mouseX >= bindBoxX && mouseX <= bindBoxX + BIND_BOX_WIDTH &&
                mouseY >= bindBoxY && mouseY <= bindBoxY + BIND_BOX_HEIGHT;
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