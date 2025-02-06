package dev.px.leapfrog.UI.Containers;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;

public abstract class AbstractComponent implements Global {

    public Vec2d position;
    public int width, height;

    public AbstractComponent(Vec2d position, int width, int height) {
        this.position = position;
        this.width = width;
        this.height = height;
    }

    public abstract void draw(DrawContext context, double mouseX, double mouseY, float delta);
    public abstract void mouseClicked(double mouseX, double mouseY, int button);
    public abstract void mouseReleased(double mouseX, double mouseY, int button);


    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= this.position.x && mouseX <= this.position.x + width && mouseY >= this.position.y && mouseY <= this.position.y + height;
    }

    public Vec2d getPosition() {
        return position;
    }

    public void setPosition(Vec2d position) {
        this.position = position;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }
}
