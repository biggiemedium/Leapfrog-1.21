package dev.px.leapfrog.UI.Hud.API.GUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.Element;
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
 *
 * Updated to work with the new Element architecture using ElementPosition and ElementRenderer.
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
        if (editingEnabled) {
            Leapfrog.ELEMENT.getHudEditorSettings().updateGlobalSettings();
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
     * Updated to work with the new ElementPosition component
     */
    public boolean onMouseClicked(double mouseX, double mouseY, int button, boolean editingEnabled) {
        if (!editingEnabled) return false;

        // Iterate in reverse order to handle layering correctly
        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);

            if (!element.isToggled() || !element.isHovered(mouseX, mouseY)) {
                continue;
            }

            if (button == 0) { // Left click - start dragging
                if (element.isLocked()) {
                    return true; // Consume the event but don't start dragging
                }

                startDragging(element, mouseX, mouseY);
                return true;

            } else if (button == 1) { // Right click - toggle element
                element.toggle();
                return true;

            } else if (button == 2) { // Middle click - stop dragging/scaling
                if (element.isLocked()) {
                    return true; // Consume the event but don't do anything
                }

                // Stop any current dragging operation
                if (isDragging && draggedElement == element) {
                    stopDragging();
                }

                // Let the element handle the middle click through its position component
                element.mouseClicked(mouseX, mouseY, button, editingEnabled);
                return true;
            }
        }

        return false;
    }

    /**
     * Handles mouse release events to stop dragging and scaling operations
     * Updated to work with the new ElementPosition component
     */
    public boolean onMouseReleased(double mouseX, double mouseY, int button, boolean editingEnabled) {
        if (!editingEnabled) return false;

        boolean handled = false;

        // Handle dragging stop
        if (isDragging && draggedElement != null && button == 0) {
            stopDragging();
            handled = true;
        }

        // Let all elements handle mouse release for cleanup
        for (Element element : Leapfrog.ELEMENT) {
            element.mouseReleased(mouseX, mouseY, button);
        }

        return handled;
    }

    /**
     * Handles mouse drag events for element positioning
     * Updated to work with the new ElementPosition component
     */
    public boolean onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, boolean editingEnabled) {
        if (!editingEnabled) return false;

        if (isDragging && draggedElement != null && !draggedElement.isLocked()) {
            // Update the element's position through its position component
            draggedElement.update(mouseX, mouseY);
            return true;
        }

        return false;
    }

    /**
     * Renders all HUD elements with proper layering and edit mode visuals
     * Uses the new renderInGame method that handles edit mode internally
     */
    private void renderElements(MatrixStack matrices, int mouseX, int mouseY, float delta, boolean editingEnabled) {
        for (Element element : Leapfrog.ELEMENT) {
            // Skip the dragged element here - it will be rendered separately for proper layering
            if (element.isToggled() && element != draggedElement) {
                element.renderInGame(matrices, mouseX, mouseY, delta, editingEnabled);
            }
        }
    }

    /**
     * Handles the special rendering and positioning of the currently dragged element
     * Updated to work with the new snapping system and ElementPosition
     */
    private void handleDraggedElement(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        if (isDragging && draggedElement != null && !draggedElement.isLocked()) {
            // Handle snapping through the layout handler
            Vec2d snappedPos = layoutHandler.handleSnapping(draggedElement, Leapfrog.ELEMENT, mouseX, mouseY);
            draggedElement.setPosition(snappedPos);

            // Render the dragged element on top of everything else
            draggedElement.renderInGame(matrices, mouseX, mouseY, delta, true);

            // Render snap guides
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
                // Draw horizontal center line
                Leapfrog.NANOVG.drawLine(0, centerY, screenWidth, centerY, CENTER_LINE_COLOR, SNAP_LINE_WIDTH);

                // Draw vertical center line
                Leapfrog.NANOVG.drawLine(centerX, 0, centerX, screenHeight, CENTER_LINE_COLOR, SNAP_LINE_WIDTH);

                // Draw center dot with slightly higher opacity
                Color centerDot = new Color(CENTER_LINE_COLOR.getRed(), CENTER_LINE_COLOR.getGreen(),
                        CENTER_LINE_COLOR.getBlue(), Math.min(255, CENTER_LINE_COLOR.getAlpha() + 60));
                Leapfrog.NANOVG.drawCircle(centerX, centerY, 2.0f, centerDot);

            } finally {
                Leapfrog.NANOVG.restoreState();
            }
        } else {
            // Fallback to RenderUtil if NanoVG is not available
            RenderUtil.drawLine(matrices, 0, centerY, screenWidth, centerY, SNAP_LINE_WIDTH, CENTER_LINE_COLOR.getRGB());
            RenderUtil.drawLine(matrices, centerX, 0, centerX, screenHeight, SNAP_LINE_WIDTH, CENTER_LINE_COLOR.getRGB());
        }
    }

    /**
     * Initiates dragging operation for the specified element
     * Updated to work with the new ElementPosition component
     */
    private void startDragging(Element element, double mouseX, double mouseY) {
        isDragging = true;
        draggedElement = element;

        // Start dragging through the element's position component
        element.mouseClicked(mouseX, mouseY, 0, true);
    }

    /**
     * Initiates scaling operation for the specified element
     * Updated to work with the new ElementPosition component
     */
    private void startScaling(Element element) {
        // Stop any current dragging operation
        if (element.isDragging()) {
            element.mouseReleased(0, 0, 0); // Force stop dragging
        }

        // If this element was being dragged by the editor, stop that too
        if (isDragging && draggedElement == element) {
            stopDragging();
        }
    }

    /**
     * Stops the current dragging operation and resets state
     * Updated to work with the new ElementPosition component
     */
    private void stopDragging() {
        if (draggedElement != null) {
            // Stop dragging through the element's position component
            draggedElement.mouseReleased(0, 0, 0);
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
     * Updated to properly clean up with the new architecture
     */
    public void forceStopDragging() {
        if (isDragging) {
            stopDragging();
        }
    }

    /**
     * Updates all elements - should be called regularly to handle position updates
     * This ensures that elements can update their positions during dragging
     */
    public void updateElements(double mouseX, double mouseY, boolean editingEnabled) {
        if (!editingEnabled) return;

        for (Element element : Leapfrog.ELEMENT) {
            element.update(mouseX, mouseY);
        }
    }

    /**
     * Resets all elements to their default positions
     */
    public void resetAllPositions() {
        for (Element element : Leapfrog.ELEMENT) {
            element.resetPosition();
        }

        // Stop any current dragging operation
        if (isDragging) {
            forceStopDragging();
        }
    }

    /**
     * Toggles the locked state of all elements
     */
    public void toggleAllLocked(boolean locked) {
        for (Element element : Leapfrog.ELEMENT) {
            element.setLocked(locked);
        }

        // If locking all elements while dragging, stop dragging
        if (locked && isDragging) {
            forceStopDragging();
        }
    }
}