
package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.Impl;

import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Setting.SettingButton;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class BooleanButton extends SettingButton<Boolean> {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float TOGGLE_SQUARE_SIZE = 10f;
    private static final float TOGGLE_SQUARE_PADDING = 5f;

    private final Animation toggleAnimation;

    public BooleanButton(Vec2d position, Vec2d size, BooleanSetting setting) {
        super(position, size, setting);
        this.toggleAnimation = new Animation(200, setting.getValue(), Easing.LINEAR);
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered2(mouseX, mouseY);
        boolean isEnabled = setting.getValue();
        toggleAnimation.setState(isEnabled);

        // Calculate actual Y position
        float actualY = (float) getPosition().y;

        // Draw hover effect
        if (isHovered) {
            RenderUtil.drawRoundedRectShader(
                    context.getMatrices(),
                    (float) getPosition().x - 1f,
                    actualY - 1f,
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
                actualY,
                (float) getSize().x,
                (float) getSize().y,
                CORNER_RADIUS,
                255,
                new Color(30, 30, 30)
        );

        // Draw toggle indicator
        float indicatorX = (float) (getPosition().x + getSize().x - TOGGLE_SQUARE_SIZE - TOGGLE_SQUARE_PADDING);
        float indicatorY = (float) (getPosition().y + (getSize().y - TOGGLE_SQUARE_SIZE) / 2);

        if (isEnabled) {
            float indicatorSize = TOGGLE_SQUARE_SIZE * (float) toggleAnimation.getAnimationFactor();
            RenderUtil.drawRoundedRectShader(
                    context.getMatrices(),
                    indicatorX,
                    indicatorY,
                    indicatorSize,
                    indicatorSize,
                    CORNER_RADIUS,
                    255,
                    ColorUtil.getClientColorInterpolation()[0],
                    ColorUtil.getClientColorInterpolation()[1],
                    ColorUtil.getClientColorInterpolation()[2],
                    ColorUtil.getClientColorInterpolation()[3]);
        }

        // Draw text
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
        if (button == 0 && isHovered2(mouseX, mouseY)) {
            setting.setValue(!setting.getValue());
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {

    }

    private boolean isHovered2(double mouseX, double mouseY) {
        return mouseX >= getPosition().x &&
                mouseX <= getPosition().x + getSize().x &&
                mouseY >= getPosition().y &&
                mouseY <= getPosition().y + getSize().y;
    }
}
