package dev.px.leapfrog.UI.GUI.CSGOGUI.Components.Theme;

import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.UI.Containers.AbstractComponent;
import net.minecraft.client.gui.DrawContext;

import java.util.LinkedList;

public class ThemeHBox extends AbstractComponent {

    private LinkedList<AbstractComponent> components;
    private float spacing;
    private float offsetX;
    private float minOffset;
    private float maxOffset;

    public ThemeHBox(Vec2d position, float width, float height, float spacing) {
        super(position, new Vec2d(width, height));
        this.spacing = spacing;
        this.components = new LinkedList<>();
        this.offsetX = 0;
        this.minOffset = 0;
    }

    public void addComponent(AbstractComponent component) {
        components.add(component);
        updateMaxOffset();
    }

    private void updateMaxOffset() {
        if (components.isEmpty()) return;

        float totalWidth = 0;
        for (AbstractComponent component : components) {
            totalWidth += component.getSize().x + spacing;
        }
        totalWidth -= spacing;

        if (totalWidth > getSize().x) {
            this.maxOffset = (float) -(totalWidth - getSize().x);
        } else {
            this.maxOffset = 0;
        }
    }

    public LinkedList<AbstractComponent> getComponents() {
        return components;
    }

    public void setOffsetX(float newOffset) {
        // Clamp the offset between min and max values
        this.offsetX = Math.max(maxOffset, Math.min(minOffset, newOffset));
    }

    public float getOffsetX() {
        return offsetX;
    }

    @Override
    public void draw(DrawContext context, double mouseX, double mouseY, float delta) {
        context.enableScissor(
                (int) getPosition().x - 5,
                (int) getPosition().y - 5,
                (int) (getPosition().x + getSize().x + 5),
                (int) (getPosition().y + getSize().y + 5)
        );

        float currentX = (float) getPosition().x + offsetX + 5; // Start 5 pixels out
        for (AbstractComponent component : components) {
            component.setPosition(new Vec2d(currentX, getPosition().y));
            component.draw(context, mouseX, mouseY, delta);
            currentX += component.getSize().x + spacing;
        }

        context.disableScissor();
    }

    @Override
    public void setPosition(Vec2d position) {
        super.setPosition(position);
        updateMaxOffset();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        for (AbstractComponent component : components) {
            component.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        for (AbstractComponent component : components) {
            component.mouseReleased(mouseX, mouseY, button);
        }
    }
}
