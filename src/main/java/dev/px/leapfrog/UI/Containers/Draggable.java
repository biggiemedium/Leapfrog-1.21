package dev.px.leapfrog.UI.Containers;

import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

public class Draggable {

    public boolean dragging;
    public Vec2d dragPositions;

    public Draggable() {
        this.dragging = false;
        this.dragPositions = new Vec2d(0, 0);
    }

    public void updateDragging(Vec2d position, double mouseX, double mouseY) {
        if (dragging) {
            position.x = mouseX - dragPositions.getX();
            position.y = mouseY - dragPositions.getY();
        }
    }

    public void setDragPositions(Vec2d dragPositions) {
        this.dragPositions = dragPositions;
    }

    public boolean isDragging() {
        return dragging;
    }
}
