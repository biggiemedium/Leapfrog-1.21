package dev.px.leapfrog.UI.GUI.CSGOGUI;

import dev.px.leapfrog.UI.Containers.Container;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.CategoryContainer;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.MainDisplayContainer;
import dev.px.leapfrog.UI.GUI.CSGOGUI.Containers.TextDisplayContainer;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IKey;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;

/**
 * @author px
 * This will be used for CSGO GUI's
 *
 */
public final class MasterContainer implements IComponent, IScroll, IKey {

    private static final float PADDING = 9f;
    private static final float CATEGORY_WIDTH = 80f;
    private static final float TEXT_HEIGHT = 25f;
    private static final float DISPLAY_PADDING = 4f;

    private Vec2d position;
    private Vec2d size;
    private Animation openAnimation;
    private Draggable drag;

    // Containers
    private Container categoryContainer;
    private Container textDisplayContainer;
    private Container mainDisplayContainer;

    public MasterContainer(Vec2d position) {
        this.position = position;
        this.size = new Vec2d(350, 260);
        this.drag = new Draggable();
        setupContainers();
        this.openAnimation = new Animation(100, false, Easing.LINEAR);
    }

    private void setupContainers() {
        float containerWidth = (float) size.x - CATEGORY_WIDTH - 2 * PADDING;

        this.categoryContainer = new CategoryContainer(new Vec2d(position.x, position.y), new Vec2d(CATEGORY_WIDTH, size.y), new Color(28, 28, 28));
        this.textDisplayContainer = new TextDisplayContainer(new Vec2d(position.x + CATEGORY_WIDTH + PADDING, position.y + PADDING),
                new Vec2d(containerWidth, TEXT_HEIGHT),
                ((CategoryContainer) categoryContainer),
                new Color(25, 25, 25));
        this.mainDisplayContainer = new MainDisplayContainer(
                new Vec2d(position.x + CATEGORY_WIDTH + PADDING, position.y + 2 * PADDING + TEXT_HEIGHT + DISPLAY_PADDING),
                new Vec2d(containerWidth, size.y - 3 * PADDING - TEXT_HEIGHT - DISPLAY_PADDING),
                ((CategoryContainer) categoryContainer),
                new Color(25, 25, 25));
    }

    public void init() {
        // Initialize any additional components or settings here
    }

    private void updateContainerDragging() {
        this.categoryContainer.setPosition(new Vec2d(this.position.x, this.position.y));
        this.textDisplayContainer.setPosition(new Vec2d(position.x + categoryContainer.getSize().x + PADDING, position.y + PADDING));
        this.mainDisplayContainer.setPosition(new Vec2d(position.x + categoryContainer.getSize().x + PADDING, position.y + 2 * PADDING + TEXT_HEIGHT + DISPLAY_PADDING));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        updateContainerDragging(); // BEFORE AND AFTER THE DRAG FOR SMOOTHNESS
        drag.updateDragging(position, mouseX, mouseY);
        updateContainerDragging();

        // Main Frame
        context.getMatrices().push();

        // Default layer
        RenderUtil.drawRoundedRectShader(context.getMatrices(), (float) position.x, (float) position.y, (float) size.x, (float) size.y, 4, 255,
                new Color(30, 30, 30),
                new Color(30, 30, 30),
                new Color(30, 30, 30),
                new Color(30, 30, 30));

        ((CategoryContainer) categoryContainer).render(context, mouseX, mouseY, delta);
        ((TextDisplayContainer) textDisplayContainer).render(context, mouseX, mouseY, delta);
        ((MainDisplayContainer) mainDisplayContainer).render(context, mouseX, mouseY, delta);
        context.getMatrices().pop();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        ((CategoryContainer) categoryContainer).mouseClicked(mouseX, mouseY, button);
        ((MainDisplayContainer) mainDisplayContainer).mouseClicked(mouseX, mouseY, button);

        switch (button) {
            case 0 -> {
                if (RenderUtil.isMouseOver(this.position.x, this.position.y, this.size.x, 40, mouseX, mouseY)) {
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

        ((CategoryContainer) categoryContainer).mouseReleased(mouseX, mouseY, button);
        ((MainDisplayContainer) mainDisplayContainer).mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onPress(int keyCode, int scanCode, int modifiers) {
        ((MainDisplayContainer) mainDisplayContainer).onPress(keyCode, scanCode, modifiers);

    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        ((MainDisplayContainer) mainDisplayContainer).onScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public Vec2d getPosition() {
        return position;
    }

    public void setPosition(Vec2d position) {
        this.position = position;
    }
}
