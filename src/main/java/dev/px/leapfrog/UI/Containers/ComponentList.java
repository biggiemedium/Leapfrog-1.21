package dev.px.leapfrog.UI.Containers;

import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;

import java.util.LinkedList;

public class ComponentList<T extends AbstractComponent> {

    private LinkedList<T> components;

    public ComponentList() {
        this.components = new LinkedList<>();
    }


    /**
     * Adds a new component to the list.
     *
     * @param component the component to add
     */
    public void addComponent(T component) {
        this.components.add(component);
    }

    /**
     * Removes a component from the list.
     *
     * @param component the component to remove
     */
    public void removeComponent(T component) {
        this.components.remove(component);
    }

    /**
     * Clears all components from the list.
     */
    public void clearComponents() {
        this.components.clear();
    }

    /**
     * Renders all components in the list.
     *
     * @param context the drawing context
     * @param mouseX  the current mouse X position
     * @param mouseY  the current mouse Y position
     * @param delta   the time delta
     */
    public void renderComponents(DrawContext context, int mouseX, int mouseY, float delta) {
        for (T component : components) {
            component.draw(context, mouseX, mouseY, delta);
        }
    }

    /**
     * Handles mouse click events for all components.
     *
     * @param mouseX the mouse X position
     * @param mouseY the mouse Y position
     * @param button the mouse button clicked
     */
    public void handleMouseClicked(double mouseX, double mouseY, int button) {
        for (T component : components) {
            if (component.isHovered(mouseX, mouseY)) {
                component.mouseClicked(mouseX, mouseY, button);
                break; // Stops after the first hovered component handles the event
            }
        }
    }

    /**
     * Updates the position of all components relative to a base position.
     *
     * @param baseX the base X position
     * @param baseY the base Y position
     */
    public void updateComponentPositions(double baseX, double baseY) {
        for (T component : components) {
            component.setPosition(new Vec2d(baseX + component.getPosition().x, baseY + component.getPosition().y));
        }
    }

    /**
     * Gets the list of components.
     *
     * @return the list of components
     */
    public LinkedList<T> getComponents() {
        return components;
    }
}
