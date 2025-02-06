package dev.px.leapfrog.UI.GUI.CSGOGUI;

import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.CategoryBarContainer;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.ModsBarContainer;
import dev.px.leapfrog.Util.Interfaces.IComponent;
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
public class MasterContainer implements IComponent {

    private Vec2d position;
    private Vec2d size;
    private Animation openAnimation;
    private Draggable drag;

    private Container moduleContainer;
    private Container categoryContainer;

    public MasterContainer(Vec2d position) {
        this.position = position;
        this.size = new Vec2d(370, 280);
        this.drag = new Draggable();

        this.moduleContainer = new ModsBarContainer(new Vec2d(position.x, position.y), new Vec2d(position.x / 4, position.y), new Color(20, 20, 20));
        this.categoryContainer = new CategoryBarContainer(new Vec2d(position.x, position.y), new Vec2d(size.x, 30), new Color(20, 20, 20));

    }

    public void init() {
        this.openAnimation = new DecelerateAnimation(500, 1, Direction.BACKWARDS);
        this.openAnimation.setDirection(Direction.FORWARDS);
    }

    private void updateContainerDragging() {
        this.categoryContainer.getPosition().x = position.x;
        this.categoryContainer.getPosition().y = position.y;

    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        drag.updateDragging(position, mouseX, mouseY);
        updateContainerDragging();

        context.getMatrices().push();
        //context.getMatrices().translate(0, (double) (position.y - (30 * openAnimation.getValue())), 0);

        // Main Frame
        // outer layer
        //RenderUtil.drawRectShader(context.getMatrices(), (float) position.x - 1, (float) position.y - 1 , (float) size.x + 2, (float) size.y + 2, 4, 255,
        //        new Color(28, 28, 28),
        //        new Color(28, 28, 28),
        //        new Color(28, 28, 28),
        //        new Color(28, 28, 28));

        // Default layer
        RenderUtil.drawRectShader(context.getMatrices(), (float) position.x, (float) position.y, (float) size.x, (float) size.y, 4, 255,
                new Color(24, 24, 24),
                new Color(24, 24, 24),
                new Color(24, 24, 24),
                new Color(24, 24, 24));

        ((CategoryBarContainer) this.categoryContainer).render(context, mouseX, mouseY, delta);

        context.getMatrices().pop();


        context.getMatrices().push();
        //((ModsBarContainer) this.moduleContainer).render(context, mouseX, mouseY, delta);
        context.getMatrices().pop();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        switch (button) {
            case 0:
                if(RenderUtil.isMouseOver(this.position.x,  this.position.y, this.size.x, 40, mouseX, mouseY)) {
                    this.drag.dragging = true;
                    this.drag.dragPositions.x = (mouseX - position.x);
                    this.drag.dragPositions.y = (mouseY - position.y);

                }
                break;
        }

    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        drag.dragging = false;
    }

}
