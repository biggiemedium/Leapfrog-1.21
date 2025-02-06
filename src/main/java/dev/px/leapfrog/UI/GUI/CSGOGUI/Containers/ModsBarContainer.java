package dev.px.leapfrog.UI.GUI.CSGOGUI.Containers;

import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class ModsBarContainer extends Container implements IComponent {

    private Color color;

    public ModsBarContainer(Vec2d position, Vec2d size, Color color) {
        super(position, size);
        this.color = color;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        RenderUtil.drawRectShader(context.getMatrices(), (float) getPosition().x, (float) getPosition().x, (float) getSize().x, (float) getSize().y, 4, 255, color);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {

    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {

    }
}
