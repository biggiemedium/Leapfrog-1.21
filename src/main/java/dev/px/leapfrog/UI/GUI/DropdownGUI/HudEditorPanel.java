package dev.px.leapfrog.UI.GUI.DropdownGUI;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Hud.API.LayoutHandler;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Interfaces.IComponent;
import dev.px.leapfrog.Util.Interfaces.IScroll;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Panel for editing HUD elements directly within the client GUI
 * Instead of being a separate screen, this integrates with the tab system
 */
public class HudEditorPanel implements IComponent, IScroll, Global {

    private Vec2d position;
    private float width;
    private boolean isDragging = false;
    private Element draggedElement = null;
    private final LayoutHandler layoutHandler;
    private static final float SNAP_LINE_WIDTH = 1.0f;
    private static final int SNAP_LINE_COLOR = 0x4FFFFFFF;

    /**
     * Track the mouse position for dragging operations
     */
    private double lastMouseX;
    private double lastMouseY;

    /**
     * Creates a new HUD editor panel
     */
    public HudEditorPanel(Vec2d position, float width) {
        this.position = position;
        this.width = width;
        this.layoutHandler = new LayoutHandler();
    }

    /**
     * Renders the HUD editor panel
     */
    public void render(DrawContext context, int mouseX, int mouseY, float delta, long vg) {
        MatrixStack matrices = context.getMatrices();

        // Update dragged element position if dragging
        if (isDragging && draggedElement != null && !draggedElement.isLocked()) {
            // Use layoutHandler to get snapped position
            Vec2d snappedPos = layoutHandler.handleSnapping(draggedElement, Leapfrog.ELEMENT, mouseX, mouseY);
            draggedElement.setPosition(snappedPos);
        }

        NanoVGRenderer.save(vg);

        drawCenterLines(matrices);

        // Render all enabled elements except the one being dragged
        for (Element element : Leapfrog.ELEMENT) {
            if (element.isToggled() && element != draggedElement) {
                element.renderWithScale(matrices, mouseX, mouseY, delta);
            }
        }

        // Render the dragged element last so it appears on top
        if (isDragging && draggedElement != null && !draggedElement.isLocked()) {
            draggedElement.renderWithScale(matrices, mouseX, mouseY, delta);
            layoutHandler.renderSnapLines(matrices);
        }

        NanoVGRenderer.restore(vg);

        // Update last mouse position
        lastMouseX = mouseX;
        lastMouseY = mouseY;
    }

    /**
     * Draws center alignment lines for the editor
     */
    private void drawCenterLines(MatrixStack matrices) {
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        RenderUtil.drawLine(
                matrices,
                0,
                screenHeight / 2.0f,
                screenWidth,
                screenHeight / 2.0f,
                SNAP_LINE_WIDTH,
                SNAP_LINE_COLOR
        );

        RenderUtil.drawLine(
                matrices,
                screenWidth / 2.0f,
                0,
                screenWidth / 2.0f,
                screenHeight,
                SNAP_LINE_WIDTH,
                SNAP_LINE_COLOR
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        render(context, mouseX, mouseY, delta, NanoVGRenderer.getContext());
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        // Check all elements in reverse order (top to bottom in z-order)
        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (element.isToggled() && element.isHovered(mouseX, mouseY)) {
                if (button == 0) { // Left click for dragging
                    if (element.isLocked()) {
                        return;
                    }

                    // Start dragging
                    isDragging = true;
                    draggedElement = element;
                    element.getDrag().dragging = true;
                    element.getDrag().dragPositions.x = mouseX - element.getPosition().x;
                    element.getDrag().dragPositions.y = mouseY - element.getPosition().y;
                    lastMouseX = mouseX;
                    lastMouseY = mouseY;
                    return;
                } else if (button == 1) { // Right click to toggle
                    element.toggle();
                    return;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (isDragging && draggedElement != null && button == 0) {
            // End dragging
            draggedElement.getDrag().dragging = false;
            isDragging = false;
            draggedElement = null;
            layoutHandler.reset();
        }
    }

    @Override
    public void onScroll(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // Handle scaling of elements via scroll
        for (int i = Leapfrog.ELEMENT.size() - 1; i >= 0; i--) {
            Element element = Leapfrog.ELEMENT.get(i);
            if (element.isToggled() && !element.isLocked() && element.isHovered(mouseX, mouseY)) {
                element.handleScroll(verticalAmount);
                return;
            }
        }
    }

    /**
     * Handles mouse dragging for moving elements
     */
    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDragging && draggedElement != null && !draggedElement.isLocked() && button == 0) {
            // Use the drag object's positions to calculate the new element position
            double newX = mouseX - draggedElement.getDrag().dragPositions.x;
            double newY = mouseY - draggedElement.getDrag().dragPositions.y;
            draggedElement.setPosition(new Vec2d(newX, newY));

            // Update last mouse position
            lastMouseX = mouseX;
            lastMouseY = mouseY;
        }
    }

    /**
     * Sets the position of the editor panel
     */
    public void setPosition(Vec2d position) {
        this.position = position;
    }

    /**
     * Gets the position of the editor panel
     */
    public Vec2d getPosition() {
        return position;
    }

    /**
     * Sets the width of the editor panel
     */
    public void setWidth(float width) {
        this.width = width;
    }

    /**
     * Gets the width of the editor panel
     */
    public float getWidth() {
        return width;
    }
}