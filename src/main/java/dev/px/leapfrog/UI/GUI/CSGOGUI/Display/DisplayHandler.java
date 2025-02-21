package dev.px.leapfrog.UI.GUI.CSGOGUI.Display;

import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import net.minecraft.client.gui.DrawContext;

public abstract class DisplayHandler {
    protected Vec2d position;
    protected Vec2d size;

    public DisplayHandler(Vec2d position, Vec2d size) {
        this.position = position;
        this.size = size;
    }

    public abstract void render(DrawContext context, float mouseX, float mouseY, float delta);
    public abstract void mouseClicked(double mouseX, double mouseY, int button);
    public abstract void mouseReleased(double mouseX, double mouseY, int button);
    public abstract void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount);
    public abstract void onPress(int keyCode, int scanCode, int modifiers);

    public Vec2d getPosition() {
        return position;
    }

    public Vec2d getSize() {
        return size;
    }

    public void setPosition(Vec2d position) {
        this.position = position;
    }

    public void setSize(Vec2d size) {
        this.size = size;
    }
}