package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Math.Vector.Mutable.Vec2D;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class BooleanButton extends SettingButton<Boolean> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float TOGGLE_SQUARE_SIZE = 10f; // Make sure this isn't too small
    private static final float TOGGLE_SQUARE_PADDING = 5f;

    private final Animation toggleAnimation;

    public BooleanButton(Vec2d position, Vec2d size, BooleanSetting setting) {
        super(position, size, setting);
        this.toggleAnimation = new Animation(200, setting.getValue(), Easing.LINEAR);
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered2(mouseX, mouseY);
        toggleAnimation.setState(setting.getValue().booleanValue());

        // Draw hover outline first (if hovered)
        if (isHovered) {
            RenderUtil.drawRectShader(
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
        RenderUtil.drawRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                CORNER_RADIUS,
                255,
                new Color(30, 30, 30)
        );

        // Draw toggle indicator - adjusted size and position
        float indicatorSize = TOGGLE_SQUARE_SIZE * (float) toggleAnimation.getAnimationFactor();
        float centerOffset = (TOGGLE_SQUARE_SIZE - indicatorSize) / 2;
        float indicatorX = (float) (getPosition().x + getSize().x - TOGGLE_SQUARE_SIZE - TOGGLE_SQUARE_PADDING + centerOffset);
        float indicatorY = (float) (getPosition().y + (getSize().y - TOGGLE_SQUARE_SIZE) / 2 + centerOffset);

        // Draw base square (always visible)
        RenderUtil.drawRectShader(
                context.getMatrices(),
                indicatorX - centerOffset,
                indicatorY - centerOffset,
                TOGGLE_SQUARE_SIZE,
                TOGGLE_SQUARE_SIZE,
                CORNER_RADIUS,
                255,
                new Color(40, 40, 40)
        );

        // Draw animated client-colored square
        if (setting.getValue() || toggleAnimation.getAnimationFactor() > 0) {
            RenderUtil.drawRectShaderClientColor(
                    context.getMatrices(),
                    indicatorX,
                    indicatorY,
                    indicatorSize,
                    indicatorSize,
                    2f,
                    255
            );
        }

        // Draw setting name
        String settingName = setting.getName();
        FontUtil.regular_bold16.drawString(
                context.getMatrices(),
                settingName,
                (float) getPosition().x + TEXT_PADDING,
                (float) getPosition().y + (getSize().y / 2) - (FontUtil.regular_bold16.getFontHeight(settingName) / 2),
                new Color(255, 255, 255).getRGB()
        );
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovered2(mouseX, mouseY) && button == 0) {
            setting.setValue(!setting.getValue());
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // Not needed for this implementation
    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }
}
