package dev.px.leapfrog.UI.Containers;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;

public abstract class AbstractComponent implements Global {

    public Vec2d position;
    public Vec2d size;

    public AbstractComponent(Vec2d position, int width, int height) {
        this.position = position;
        this.size = new Vec2d(width, height);
    }

    public AbstractComponent(Vec2d position, Vec2d size) {
        this.position = position;
        this.size = size;
    }

    public abstract void draw(DrawContext context, double mouseX, double mouseY, float delta);
    public abstract void mouseClicked(double mouseX, double mouseY, int button);
    public abstract void mouseReleased(double mouseX, double mouseY, int button);
    public void onPress(int keyCode, int scanCode, int modifiers) {

    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= this.position.x && mouseX <= this.position.x + size.x && mouseY >= this.position.y && mouseY <= this.position.y + size.y;
    }

    public Vec2d getPosition() {
        return position;
    }

    public void setPosition(Vec2d position) {
        this.position = position;
    }

    public Vec2d getSize() {
        return size;
    }

    public void setSize(Vec2d size) {
        this.size = size;
    }
}
