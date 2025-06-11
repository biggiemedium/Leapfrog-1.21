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
                }
            }
        }
        return false;
    }

    /**
     * Handles mouse release events to stop dragging operations
     */
    public boolean onMouseReleased(double mouseX, double mouseY, int button, boolean editingEnabled) {
        if (!editingEnabled) return false;

        if (isDragging && draggedElement != null && button == 0) {
            stopDragging();
            return true;
        }
        return false;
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
     * Handles scroll wheel events for element scaling
     */
    public boolean onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount, boolean editingEnabled) {
        if (!editingEnabled) return false;

        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (element.isToggled() && !element.isLocked() && element.isHovered(mouseX, mouseY)) {
                element.handleScroll(verticalAmount, editingEnabled);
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
            /**
             * Use NanoVG for perfectly smooth center lines
             */
            Leapfrog.NANOVG.saveState();

            try {
                /**
                 * Draw horizontal center line across the full screen width
                 */
                Leapfrog.NANOVG.drawLine(0, centerY, screenWidth, centerY, CENTER_LINE_COLOR, SNAP_LINE_WIDTH);

                /**
                 * Draw vertical center line across the full screen height
                 */
                Leapfrog.NANOVG.drawLine(centerX, 0, centerX, screenHeight, CENTER_LINE_COLOR, SNAP_LINE_WIDTH);

                /**
                 * Add subtle center point indicator for precise alignment
                 */
                Color centerDot = new Color(CENTER_LINE_COLOR.getRed(), CENTER_LINE_COLOR.getGreen(),
                        CENTER_LINE_COLOR.getBlue(), CENTER_LINE_COLOR.getAlpha() + 60);
                Leapfrog.NANOVG.drawCircle(centerX, centerY, 2.0f, centerDot);

            } finally {
                Leapfrog.NANOVG.restoreState();
            }
        } else {
            /**
             * Fallback to standard rendering when NanoVG is unavailable
             */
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
     * Checks if the editor is currently in a dragging state
     */
    public boolean isDragging() {
        return isDragging;
    }

    /**
     * Gets the currently dragged element, if any
     */
    public Element getDraggedElement() {
        return draggedElement;
    }

    /**
     * Forces the editor to stop any current dragging operation
     */
    public void forceStopDragging() {
        if (isDragging) {
            stopDragging();
        }
    }
}