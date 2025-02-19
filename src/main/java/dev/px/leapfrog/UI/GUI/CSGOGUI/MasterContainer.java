package dev.px.leapfrog.UI.GUI.CSGOGUI;

import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.CategoryContainer;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.MainDisplayContainer;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.TextDisplayContainer;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Direction;
import dev.px.leapfrog.Util.Render.Animation.Impl.DecelerateAnimation;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * @author px
 * This will be used for CSGO GUI's
 *
 */
public class MasterContainer implements IComponent, IScroll {

    private Vec2d position;
    private Vec2d size;
    private Animation openAnimation;
    private Draggable drag;

    // Containers
    private Container categoryContainer;
    private Container categoryDisplay;
    private Container display;

    public MasterContainer(Vec2d position) {
        this.position = position;
        this.size = new Vec2d(370, 280);
        this.drag = new Draggable();

        this.categoryContainer = new CategoryContainer(new Vec2d(position.x, position.y), new Vec2d(100, size.y), new Color(23, 23, 23));
        this.categoryDisplay = new TextDisplayContainer(new Vec2d(position.x + categoryContainer.getSize().x + 25, position.y + 15), new Vec2d(size.x - 135, 20), ((CategoryContainer) categoryContainer), 200);
        this.display = new MainDisplayContainer(new Vec2d(position.x + categoryContainer.getSize().x + 25, position.y + 40), new Vec2d(size.x - 135, 210), ((CategoryContainer) categoryContainer));
        this.openAnimation = new DecelerateAnimation(500, 1, Direction.BACKWARDS);
        this.openAnimation.setDirection(Direction.FORWARDS);
    }

    public void init() {

    }

    private void updateContainerDragging() {
        this.categoryContainer.setPosition(new Vec2d(this.position.x, this.position.y));
        this.categoryDisplay.setPosition(new Vec2d(position.x + categoryContainer.getSize().x + 15, position.y + 15));
        this.display.setPosition(new Vec2d(position.x + categoryContainer.getSize().x + 15, position.y + 55));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        updateContainerDragging(); // BEFORE AND AFTER THA DRAG FOR SMOOTHNESS
        drag.updateDragging(position, mouseX, mouseY);
        updateContainerDragging();

        // Main Frame
        context.getMatrices().push();

        // Default layer
        RenderUtil.drawRectShader(context.getMatrices(), (float) position.x, (float) position.y, (float) size.x, (float) size.y, 4, 255,
                new Color(26, 26, 26),
                new Color(26, 26, 26),
                new Color(26, 26, 26),
                new Color(26, 26, 26));


        ((CategoryContainer) categoryContainer).render(context, mouseX, mouseY, delta);
        ((TextDisplayContainer) categoryDisplay).render(context, mouseX, mouseY, delta);
        ((MainDisplayContainer) display).render(context, mouseX, mouseY, delta);
        context.getMatrices().pop();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        ((CategoryContainer) categoryContainer).mouseClicked(mouseX, mouseY, button);

        switch (button) {
            case 0 -> {
                if(RenderUtil.isMouseOver(this.position.x,  this.position.y, this.size.x, 40, mouseX, mouseY)) {
                    this.drag.dragging = true;
                    this.drag.dragPositions.x = (mouseX - position.x);
                    this.drag.dragPositions.y = (mouseY - position.y);
                }

            }
            case 1 -> {

            }

        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        drag.dragging = false;
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {

    }
}
