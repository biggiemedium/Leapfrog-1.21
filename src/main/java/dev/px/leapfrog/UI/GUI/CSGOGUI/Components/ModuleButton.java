package dev.px.leapfrog.UI.GUI.CSGOGUI.Components;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl.ModuleDisplayHandler;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.Color.ColorUtil;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class ModuleButton extends AbstractComponent {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float TOGGLE_SQUARE_SIZE = 18f;
    private static final float TOGGLE_SQUARE_PADDING = 10f;

    private final Module module;
    private final ModuleDisplayHandler handler;
    private Animation toggleAnimation;

    public ModuleButton(Vec2d position, Vec2d size, Module module, ModuleDisplayHandler handler) {
        super(position, size);
        this.module = module;
        this.handler = handler;
        this.toggleAnimation = new Animation(200, module.isToggled(), Easing.LINEAR);
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered(mouseX, mouseY);
        toggleAnimation.setState(module.isToggled());
        // Draw background with white outline if hovered

            RenderUtil.drawRectShader(
                    context.getMatrices(),
                    (float) getPosition().x - 1f,
                    (float) getPosition().y - 1f,
                    (float) getSize().x + 2f,
                    (float) getSize().y + 2f,
                    CORNER_RADIUS,
                    255,
                    isHovered ? ColorUtil.getClientColorInterpolation()[0] : Color.WHITE,
                    isHovered ? ColorUtil.getClientColorInterpolation()[1] : Color.WHITE,
                    isHovered ? ColorUtil.getClientColorInterpolation()[2] : Color.WHITE,
                    isHovered ? ColorUtil.getClientColorInterpolation()[3] : Color.WHITE
            );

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

        float indicatorX = (float) (getPosition().x + getSize().x - TOGGLE_SQUARE_SIZE - TOGGLE_SQUARE_PADDING);
        float indicatorY = (float) (getPosition().y + (getSize().y - TOGGLE_SQUARE_SIZE) / 2);

        RenderUtil.drawRectShaderClientColor(
                context.getMatrices(),
                indicatorX,
                indicatorY,
                (TOGGLE_SQUARE_SIZE) * (float) toggleAnimation.getAnimationFactor(),
                (TOGGLE_SQUARE_SIZE) * (float) toggleAnimation.getAnimationFactor(),
                CORNER_RADIUS,
                255
        );

        FontUtil.regular18.drawString(context.getMatrices(), module.getName() + (isHovered ? " <" : ""), getPosition().x + TEXT_PADDING, getPosition().y + TEXT_PADDING, new Color(255, 255, 255).getRGB());
        FontUtil.regular12.drawString(context.getMatrices(), module.getDescription(), getPosition().x + TEXT_PADDING, getPosition().y + (getSize().y - FontUtil.regular14.getFontHeight(module.getName())), new Color(107, 106, 106).getRGB());
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovered(mouseX, mouseY)) {
            switch (button) {
                case 0 -> {
                    module.toggle();
                }
                case 1 -> {

                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {

    }

    public Module getModule() {
        return module;
    }
}
