package dev.px.leapfrog.UI.GUI.CSGOGUI.Containers;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.UI.Containers.VBox;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Components.CategoryButton;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

public class CategoryContainer extends Container implements IComponent {

    public final Color backgroundColor;
    private final String titleText;
    public CategoryButton selectedButton;

    // To make my life easier
    private static final float TITLE_SPACING = 45f;
    private static final float BUTTON_HEIGHT = 14;
    private static final float SIDE_PADDING = 10;

    public CategoryContainer(Vec2d position, Vec2d size, Color backgroundColor) {
        super(position, size);
        this.backgroundColor = backgroundColor;
        this.titleText = Leapfrog.NAME + " V" + Leapfrog.VERSION;
        initCategories();
    }

    public void initCategories() {
        float startY = (float) getPosition().y + TITLE_SPACING;
        float buttonX = (float) getPosition().x + SIDE_PADDING;

        VBox buttonArray = new VBox(
                startY,
                (float) getSize().x - (SIDE_PADDING * 2),
                BUTTON_HEIGHT,
                8
        );

        for(Type t : Type.values()) {
            buttonArray.addButton(buttonX, t.name());
        }

        buttonArray.addButton(buttonX, "Theme");

        getAbstractComponents().addAll(buttonArray.getButtons());

        if (!getAbstractComponents().isEmpty()) {
            selectedButton = (CategoryButton) getAbstractComponents().getFirst();
        }
    }


    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        RenderUtil.drawRectShader(
                context.getMatrices(),
                (float) getPosition().x,
                (float) getPosition().y,
                (float) getSize().x,
                (float) getSize().y,
                4.0f,
                255,
                backgroundColor
        );

        for(AbstractComponent component : getAbstractComponents()) {
            if(component instanceof CategoryButton button) {
                if(button == selectedButton) {
                    RenderUtil.drawRectShaderClientColor(
                            context.getMatrices(),
                            (float) button.getPosition().x - 2,
                            (float) button.getPosition().y - 2,
                            (float) button.getSize().x + 4,
                            (float) button.getSize().y + 4,
                            4.0f,
                            230);
                }
                button.draw(context, mouseX, mouseY, delta);
            }
        }

        FontUtil.regular22.drawStringWithClientColor(
                context.getMatrices(),
                titleText,
                (float) (getPosition().x + (getSize().x / 2) - (FontUtil.regular22.getStringWidth(titleText) / 2)),
                (float) getPosition().y + 5,
                255,
                true
        );
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        for(AbstractComponent component : getAbstractComponents()) {
            if(component instanceof CategoryButton categoryButton && categoryButton.isHovered(mouseX, mouseY)) {
                selectedButton = categoryButton;
                break;
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        for (AbstractComponent component : getAbstractComponents()) {
            component.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public void setPosition(Vec2d position) {
        Vec2d offset = new Vec2d(
                position.x - this.getPosition().x,
                position.y - this.getPosition().y
        );

        super.setPosition(position);

        for (AbstractComponent component : getAbstractComponents()) {
            component.setPosition(new Vec2d(
                    component.getPosition().x + offset.x,
                    component.getPosition().y + offset.y
            ));
        }
    }
}
