package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.LayoutHandler;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;

/**
 * Modular HUD editor component that can be embedded into any Screen class.
 * Handles all HUD element editing functionality including dragging, snapping,
 * scaling, and visual feedback without requiring inheritance or complex setup.
 */
public class HUDEditor implements Global {

    private final LayoutHandler layoutHandler;
    private boolean isDragging = false;
    private Element draggedElement = null;
    private Element scalingElement = null;
    private Screen parentScreen;

    private static final float SNAP_LINE_WIDTH = 1.0f;
    private static final Color CENTER_LINE_COLOR = new Color(255, 255, 255, 63);

    public HUDEditor() {
        this.layoutHandler = new LayoutHandler();
    }

    /**
     * Sets the parent screen for context awareness
     */
    public HUDEditor setParent(Screen parent) {
        this.parentScreen = parent;
        return this;
    }

    /**
     * Main render method to be called from the parent screen's render method.
     * This handles all HUD element rendering, editing overlays, and snapping visuals.
     */
    public void onRender(DrawContext context, int mouseX, int mouseY, float delta, boolean editingEnabled) {
        if (editingEnabled) {
            Leapfrog.ELEMENT.getHudEditorSettings().updateGlobalBackgroundSettings();
        }

        MatrixStack matrices = context.getMatrices();
        matrices.push();

        if (editingEnabled) {
            drawCenterLines(matrices);
        }

        renderElements(matrices, mouseX, mouseY, delta, editingEnabled);

        if (editingEnabled) {
            handleDraggedElement(matrices, mouseX, mouseY, delta);
        }

        matrices.pop();
    }

    /**
     * Handles mouse click events for element selection and interaction
     */
    public boolean onMouseClicked(double mouseX, double mouseY, int button, boolean editingEnabled) {
        if (!editingEnabled) return false;

        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (element.isToggled() && element.isHovered(mouseX, mouseY)) {
                if (button == 0) {
                    if (element.isLocked()) {
                        return true;
                    }

                    startDragging(element, mouseX, mouseY);
                    return true;
                } else if (button == 1) {
                    element.toggle();
                    return true;
                } else if (button == 2) {
                    if (element.isLocked()) {
                        return true;
                    }

                    startScaling(element);
                    element.mouseClicked(mouseX, mouseY, button, editingEnabled);
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Handles mouse release events to stop dragging and scaling operations
     */
    public boolean onMouseReleased(double mouseX, double mouseY, int button, boolean editingEnabled) {
        if (!editingEnabled) return false;

        boolean handled = false;

        if (isDragging && draggedElement != null && button == 0) {
            stopDragging();
            handled = true;
        }

        if (scalingElement != null && button == 2) {
            stopScaling();
            scalingElement.mouseReleased(mouseX, mouseY, button);
            handled = true;
        }

        return handled;
    }

    /**
     * Handles mouse drag events for element positioning
     */
    public boolean onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, boolean editingEnabled) {
        if (!editingEnabled) return false;

        if (isDragging && draggedElement != null && !draggedElement.isLocked()) {
            draggedElement.update(mouseX, mouseY);
            return true;
        }
        return false;
    }

    /**
     * Enhanced scroll handling that differentiates between normal scaling and precise scaling mode
     */
    public boolean onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount, boolean editingEnabled) {
        if (!editingEnabled) return false;

        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (element.isToggled() && !element.isLocked() && element.isHovered(mouseX, mouseY)) {
                if (element.isScaling()) {
                    element.handleScalingScroll(verticalAmount, editingEnabled);
                } else {
                    element.handleScroll(verticalAmount, editingEnabled);
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Renders all HUD elements with proper layering and edit mode visuals
     */
    private void renderElements(MatrixStack matrices, int mouseX, int mouseY, float delta, boolean editingEnabled) {
        for (Element element : Leapfrog.ELEMENT) {
            if (element.isToggled() && element != draggedElement) {
                element.renderWithScale(matrices, mouseX, mouseY, delta, editingEnabled);
            }
        }
    }

    /**
     * Handles the special rendering and positioning of the currently dragged element
     */
    private void handleDraggedElement(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        if (isDragging && draggedElement != null && !draggedElement.isLocked()) {
            Vec2d snappedPos = layoutHandler.handleSnapping(draggedElement, Leapfrog.ELEMENT, mouseX, mouseY);
            draggedElement.setPosition(snappedPos);
            draggedElement.renderWithScale(matrices, mouseX, mouseY, delta, true);
            layoutHandler.renderSnapLines(matrices);
        }
    }

    /**
     * Draws the center alignment guides using NanoVG for crisp rendering.
     * These guides help users align elements to the center of the screen.
     */
    private void drawCenterLines(MatrixStack matrices) {
        if (parentScreen == null) return;

        float screenWidth = parentScreen.width;
        float screenHeight = parentScreen.height;
        float centerX = screenWidth / 2.0f;
        float centerY = screenHeight / 2.0f;

        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
            Leapfrog.NANOVG.saveState();

            try {
                Leapfrog.NANOVG.drawLine(0, centerY, screenWidth, centerY, CENTER_LINE_COLOR, SNAP_LINE_WIDTH);
                Leapfrog.NANOVG.drawLine(centerX, 0, centerX, screenHeight, CENTER_LINE_COLOR, SNAP_LINE_WIDTH);

                Color centerDot = new Color(CENTER_LINE_COLOR.getRed(), CENTER_LINE_COLOR.getGreen(),
                        CENTER_LINE_COLOR.getBlue(), CENTER_LINE_COLOR.getAlpha() + 60);
                Leapfrog.NANOVG.drawCircle(centerX, centerY, 2.0f, centerDot);

            } finally {
                Leapfrog.NANOVG.restoreState();
            }
        } else {
            RenderUtil.drawLine(matrices, 0, centerY, screenWidth, centerY, SNAP_LINE_WIDTH, CENTER_LINE_COLOR.getRGB());
            RenderUtil.drawLine(matrices, centerX, 0, centerX, screenHeight, SNAP_LINE_WIDTH, CENTER_LINE_COLOR.getRGB());
        }
    }

    /**
     * Initiates dragging operation for the specified element
     */
    private void startDragging(Element element, double mouseX, double mouseY) {
        isDragging = true;
        draggedElement = element;
        element.getDrag().dragging = true;
        element.getDrag().setDragPositions(new Vec2d(
                mouseX - element.getPosition().x,
                mouseY - element.getPosition().y
        ));

        element.setScaling(false);
    }

    /**
     * Initiates scaling operation for the specified element
     */
    private void startScaling(Element element) {
        scalingElement = element;
        element.setScaling(true);

        if (element.getDrag().isDragging()) {
            element.getDrag().dragging = false;
        }

        if (isDragging && draggedElement == element) {
            isDragging = false;
            draggedElement = null;
        }
    }

    /**
     * Stops the current dragging operation and resets state
     */
    private void stopDragging() {
        if (draggedElement != null) {
            draggedElement.getDrag().dragging = false;
        }
        isDragging = false;
        draggedElement = null;
        layoutHandler.reset();
    }

    /**
     * Stops the current scaling operation and resets state
     */
    private void stopScaling() {
        if (scalingElement != null) {
            scalingElement.setScaling(false);
        }
        scalingElement = null;
    }

    /**
     * Checks if the editor is currently in a dragging state
     */
    public boolean isDragging() {
        return isDragging;
    }

    /**
     * Checks if the editor is currently in a scaling state
     */
    public boolean isScaling() {
        return scalingElement != null;
    }

    /**
     * Gets the currently dragged element, if any
     */
    public Element getDraggedElement() {
        return draggedElement;
    }

    /**
     * Gets the currently scaling element, if any
     */
    public Element getScalingElement() {
        return scalingElement;
    }

    /**
     * Forces the editor to stop any current dragging operation
     */
    public void forceStopDragging() {
        if (isDragging) {
            stopDragging();
        }
    }

    /**
     * Forces the editor to stop any current scaling operation
     */
    public void forceStopScaling() {
        if (isScaling()) {
            stopScaling();
        }
    }

    /**
     * Forces the editor to stop all current operations
     */
    public void forceStopAllOperations() {
        forceStopDragging();
        forceStopScaling();
    }
}