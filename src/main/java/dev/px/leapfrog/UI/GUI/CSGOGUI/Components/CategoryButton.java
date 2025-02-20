package dev.px.leapfrog.UI.GUI.CSGOGUI.Components;

import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.Containers.AlignmentType;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.CategoryContainer;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

public class CategoryButton extends AbstractComponent {

    public final String text;
    private final AlignmentType type;

    public CategoryButton(Vec2d position, Vec2d size, String text, AlignmentType type) {
        super(position, size);
        this.text = text;
        this.type = type;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        FontUtil.regular_bold20.drawString(
                context.getMatrices(),
                text,
                calculateTextX(15),
                calculateTextY(),
                -1);

    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {

    }


    private float calculateTextX(int padding) {
        float textWidth = FontUtil.regular_bold22.getStringWidth(text);

        return switch (type) {
            case LEFT -> (float) (getPosition().x + padding);
            case CENTRE -> (float) (getPosition().x + (getSize().x / 2) - (textWidth / 2));
            case RIGHT -> (float) (getPosition().x + getSize().x - textWidth - padding);
        };
    }

    private float calculateTextY() {
        float textHeight = FontUtil.regular_bold22.getStringHeight(text);
        return (float) (getPosition().y + 1 + (getSize().y / 2) - (textHeight / 2));
    }
}
