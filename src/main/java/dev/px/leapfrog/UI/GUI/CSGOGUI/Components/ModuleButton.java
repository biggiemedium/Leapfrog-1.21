package dev.px.leapfrog.UI.GUI.CSGOGUI.Components;

import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Display.impl.ModuleDisplayHandler;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Direction;
import dev.px.leapfrog.Util.Render.Animation.Impl.SmoothStepAnimation;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class ModuleButton extends AbstractComponent {

    private static final float CORNER_RADIUS = 4f;
    private static final float TEXT_PADDING = 5f;
    private static final float TOGGLE_SQUARE_SIZE = 15f;
    private static final float TOGGLE_SQUARE_PADDING = 10f;

    private final Module module;
    private final ModuleDisplayHandler handler;
    private Animation toggleAnimation;

    public ModuleButton(Vec2d position, Vec2d size, Module module, ModuleDisplayHandler handler) {
        super(position, size);
        this.module = module;
        this.handler = handler;
        this.toggleAnimation = new SmoothStepAnimation(200, 1);
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        boolean isHovered = isHovered(mouseX, mouseY);
        boolean isEnabled = module.isToggled();
        toggleAnimation.setDirection(isEnabled ? Direction.FORWARDS : Direction.BACKWARDS);

        RenderUtil.drawRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                CORNER_RADIUS,
                255,
                new Color(27, 27, 27)
        );


        float indicatorX = (float) (getPosition().x + getSize().x - TOGGLE_SQUARE_SIZE - TOGGLE_SQUARE_PADDING);
        float indicatorY = (float) (getPosition().y + (getSize().y - TOGGLE_SQUARE_SIZE) / 2);
        float animatedSize = TOGGLE_SQUARE_SIZE * (float) toggleAnimation.getValue();

        RenderUtil.drawRectShaderClientColor(
                context.getMatrices(),
                indicatorX + (TOGGLE_SQUARE_SIZE - animatedSize) / 2,
                indicatorY + (TOGGLE_SQUARE_SIZE - animatedSize) / 2,
                animatedSize,
                animatedSize,
                2f,
                255
        );

        FontUtil.regular22.drawString(context.getMatrices(), module.getName(), getPosition().x + 5, getPosition().y + 3, new Color(255, 255, 255).getRGB());
        FontUtil.regular18.drawString(context.getMatrices(), module.getDescription(), getPosition().x + 5, getPosition().y + 3 + FontUtil.regular18.getFontHeight(module.getName()), new Color(106, 106, 106));
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovered(mouseX, mouseY)) {
            switch (button) {
                case 0 -> module.toggle();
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
