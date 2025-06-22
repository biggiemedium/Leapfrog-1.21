package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

/**
 * Handles position, size, and dragging logic for HUD elements
 * Separated from Element class to improve maintainability
 */
public class ElementPosition implements Global {

    private Vec2d position;
    private Vec2d size;
    private final Vec2d defaultPosition;
    private final Draggable drag;
    private boolean locked;

    public ElementPosition(Vec2d defaultPosition, Vec2d initialSize, boolean locked) {
        this.defaultPosition = defaultPosition;
        this.position = defaultPosition;
        this.size = initialSize;
        this.locked = locked;
        this.drag = new Draggable();
    }

    /**
     * Handles mouse click for dragging
     */
    public void handleMouseClick(double mouseX, double mouseY, int button, boolean isInEditMode) {
        if (!isInEditMode || locked) return;

        if (isHovered(mouseX, mouseY)) {
            if (button == 0) {
                drag.dragging = true;
                drag.setDragPositions(new Vec2d(
                        mouseX - position.x,
                        mouseY - position.y
                ));
            } else if (button == 2) {
                drag.dragging = false;
            }
        }
    }

    /**
     * Handles mouse release
     */
    public void handleMouseRelease(double mouseX, double mouseY, int button) {
        if (button == 0 && drag.isDragging()) {
            drag.dragging = false;
        }
    }

    /**
     * Updates position during dragging
     */
    public void update(double mouseX, double mouseY) {
        if (!drag.isDragging() || locked) return;

        double newX = mouseX - drag.dragPositions.x;
        double newY = mouseY - drag.dragPositions.y;

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        newX = Math.max(0, Math.min(screenWidth - size.x, newX));
        newY = Math.max(0, Math.min(screenHeight - size.y, newY));

        position = new Vec2d(newX, newY);
    }

    /**
     * Checks if mouse is hovering over the element
     */
    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= position.x && mouseX <= position.x + size.x &&
                mouseY >= position.y && mouseY <= position.y + size.y;
    }

    /**
     * Resets position to default
     */
    public void resetPosition() {
        position = defaultPosition;
    }

    // Getters and setters
    public Vec2d getPosition() { return position; }
    public void setPosition(Vec2d position) { this.position = position; }

    public Vec2d getSize() { return size; }
    public void setSize(Vec2d size) { this.size = size; }

    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }

    public boolean isDragging() { return drag.isDragging(); }
    public Draggable getDrag() { return drag; }
}