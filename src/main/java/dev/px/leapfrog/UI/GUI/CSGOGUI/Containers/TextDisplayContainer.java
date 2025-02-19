package dev.px.leapfrog.UI.GUI.CSGOGUI.Containers;

import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

public class TextDisplayContainer extends Container implements IComponent {

    private final CategoryContainer parent;

    public TextDisplayContainer(Vec2d position, Vec2d size, CategoryContainer parent, int animationDurationMS) {
        super(position, size);
        this.parent = parent;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        RenderUtil.drawRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                4f,
                255,
                parent.backgroundColor
        );


        if (parent.selectedButton != null) {
            float textHeight = FontUtil.regular_bold24.getStringHeight(parent.selectedButton.text);

            FontUtil.regular_bold24.drawString(
                    context.getMatrices(),
                    parent.selectedButton.text,
                    handleXOffset(7),
                    (float) (getPosition().y + (getSize().y / 2) - (textHeight / 2)), // centre
                    -1
            );
        }
    }

    private double handleXOffset(int offset) {
        return (getPosition().x + offset);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
    }
}
