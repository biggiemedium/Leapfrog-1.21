package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;
import java.util.*;
import java.util.List;

public class LayoutHandler implements Global {

    private static final double SNAP_THRESHOLD = 8.0;
    private static final double CENTER_SNAP_THRESHOLD = 10.0;
    private static final Color SNAP_LINE_COLOR = new Color(232, 228, 228, 192);
    private static final Color CENTER_SNAP_COLOR = new Color(255, 255, 100, 200);
    private static final Color SELECTION_BOX_COLOR = new Color(100, 150, 255, 80);
    private static final Color SELECTION_BORDER_COLOR = new Color(100, 150, 255, 200);
    private static final Color STACKING_GUIDE_COLOR = new Color(255, 255, 100, 150);
    private static final float SNAP_LINE_WIDTH = 1.0f;
    private static final double STACKING_SNAP_DISTANCE = 12.0;
    private static final double STACKING_SPACING = 5.0;

    private Element currentElement;
    private Element snapTarget;
    private SnapAxis snapAxis;
    private StackDirection stackDirection;
    private boolean snappingToCenter;
    private CenterSnapType centerSnapType;

    private final Set<Element> selectedElements = new HashSet<>();
    private boolean isBoxSelecting = false;
    private Vec2d selectionStart;
    private Vec2d selectionEnd;

    private enum SnapAxis {
        HORIZONTAL,
        VERTICAL,
        NONE
    }

    private enum StackDirection {
        ABOVE,
        BELOW,
        LEFT,
        RIGHT,
        NONE
    }

    private enum CenterSnapType {
        HORIZONTAL_CENTER,
        VERTICAL_CENTER,
        NONE
    }

    /**
     * Renders all visual feedback for the layout system including snap lines,
     * selection boxes, stacking guides, and center line snapping
     */
    public void renderSnapLines(MatrixStack matrices) {
        if (Leapfrog.NANOVG != null && Leapfrog.NANOVG.isInitialized()) {
            renderWithNanoVG();
        } else {
            renderWithFallback(matrices);
        }
    }

    /**
     * Handles the start of box selection when right-clicking and dragging
     */
    public void startBoxSelection(double mouseX, double mouseY) {
        isBoxSelecting = true;
        selectionStart = new Vec2d(mouseX, mouseY);
        selectionEnd = new Vec2d(mouseX, mouseY);
        selectedElements.clear();
    }

    /**
     * Updates the box selection area as the mouse moves
     */
    public void updateBoxSelection(double mouseX, double mouseY) {
        if (!isBoxSelecting) return;
        selectionEnd = new Vec2d(mouseX, mouseY);
        updateSelectedElements();
    }

    /**
     * Completes the box selection process
     */
    public void finishBoxSelection() {
        isBoxSelecting = false;
        updateSelectedElements();
    }

    /**
     * Stacks selected elements vertically with consistent spacing
     * Elements are arranged from top to bottom based on their current positions
     */
    public void stackSelectedVertically() {
        if (selectedElements.size() < 2) return;

        List<Element> elements = new ArrayList<>(selectedElements);
        elements.sort(Comparator.comparingDouble(e -> e.getPosition().y));

        double currentY = elements.get(0).getPosition().y;
        for (Element element : elements) {
            if (element.isLocked()) continue;

            element.setPosition(new Vec2d(element.getPosition().x, currentY));
            currentY += (element.getSize().y * element.getScale()) + STACKING_SPACING;
        }
    }

    /**
     * Stacks selected elements horizontally with consistent spacing
     * Elements are arranged from left to right based on their current positions
     */
    public void stackSelectedHorizontally() {
        if (selectedElements.size() < 2) return;

        List<Element> elements = new ArrayList<>(selectedElements);
        elements.sort(Comparator.comparingDouble(e -> e.getPosition().x));

        double currentX = elements.get(0).getPosition().x;
        for (Element element : elements) {
            if (element.isLocked()) continue;

            element.setPosition(new Vec2d(currentX, element.getPosition().y));
            currentX += (element.getSize().x * element.getScale()) + STACKING_SPACING;
        }
    }

    /**
     * Aligns all selected elements to the top edge of the topmost element
     */
    public void alignSelectedTop() {
        if (selectedElements.size() < 2) return;

        double topY = selectedElements.stream()
                .mapToDouble(e -> e.getPosition().y)
                .min()
                .orElse(0);

        for (Element element : selectedElements) {
            if (element.isLocked()) continue;
            element.setPosition(new Vec2d(element.getPosition().x, topY));
        }
    }

    /**
     * Aligns all selected elements to the left edge of the leftmost element
     */
    public void alignSelectedLeft() {
        if (selectedElements.size() < 2) return;

        double leftX = selectedElements.stream()
                .mapToDouble(e -> e.getPosition().x)
                .min()
                .orElse(0);

        for (Element element : selectedElements) {
            if (element.isLocked()) continue;
            element.setPosition(new Vec2d(leftX, element.getPosition().y));
        }
    }

    /**
     * Centers all selected elements vertically relative to the screen center
     */
    public void centerSelectedVertically() {
        if (selectedElements.isEmpty()) return;

        int screenHeight = mc.getWindow().getScaledHeight();
        double centerY = screenHeight / 2.0;

        for (Element element : selectedElements) {
            if (element.isLocked()) continue;

            double elementCenterOffset = (element.getSize().y * element.getScale()) / 2.0;
            double newY = centerY - elementCenterOffset;
            element.setPosition(new Vec2d(element.getPosition().x, newY));
        }
    }

    /**
     * Centers all selected elements horizontally relative to the screen center
     */
    public void centerSelectedHorizontally() {
        if (selectedElements.isEmpty()) return;

        int screenWidth = mc.getWindow().getScaledWidth();
        double centerX = screenWidth / 2.0;

        for (Element element : selectedElements) {
            if (element.isLocked()) continue;

            double elementCenterOffset = (element.getSize().x * element.getScale()) / 2.0;
            double newX = centerX - elementCenterOffset;
            element.setPosition(new Vec2d(newX, element.getPosition().y));
        }
    }

    /**
     * Updates which elements are selected based on the current selection box
     */
    private void updateSelectedElements() {
        if (!isBoxSelecting) return;

        selectedElements.clear();

        double minX = Math.min(selectionStart.x, selectionEnd.x);
        double maxX = Math.max(selectionStart.x, selectionEnd.x);
        double minY = Math.min(selectionStart.y, selectionEnd.y);
        double maxY = Math.max(selectionStart.y, selectionEnd.y);

        for (Element element : Leapfrog.ELEMENT) {
            if (!element.isToggled() || element.isLocked()) continue;

            Vec2d pos = element.getPosition();
            Vec2d size = element.getSize();
            double scale = element.getScale();

            double elementMinX = pos.x;
            double elementMaxX = pos.x + (size.x * scale);
            double elementMinY = pos.y;
            double elementMaxY = pos.y + (size.y * scale);

            boolean intersects = !(elementMaxX < minX || elementMinX > maxX ||
                    elementMaxY < minY || elementMinY > maxY);

            if (intersects) {
                selectedElements.add(element);
            }
        }
    }

    /**
     * Renders all visual feedback using NanoVG for crisp graphics
     */
    private void renderWithNanoVG() {
        Leapfrog.NANOVG.saveState();

        try {
            renderSnapLinesNanoVG();
            renderCenterSnapNanoVG();
            renderStackingGuidesNanoVG();
            renderSelectionBoxNanoVG();
            renderSelectedElementsNanoVG();
        } finally {
            Leapfrog.NANOVG.restoreState();
        }
    }

    /**
     * Renders snap lines with NanoVG for precise alignment feedback
     */
    private void renderSnapLinesNanoVG() {
        if (currentElement == null || snapTarget == null || snapAxis == SnapAxis.NONE || snappingToCenter) return;

        if (snapAxis == SnapAxis.VERTICAL) {
            renderVerticalSnapLine();
        } else if (snapAxis == SnapAxis.HORIZONTAL) {
            renderHorizontalSnapLine();
        }
    }

    /**
     * Renders center line snapping indicators when elements snap to screen center
     */
    private void renderCenterSnapNanoVG() {
        if (!snappingToCenter || currentElement == null || centerSnapType == CenterSnapType.NONE) return;

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        if (centerSnapType == CenterSnapType.HORIZONTAL_CENTER) {
            float centerY = screenHeight / 2.0f;
            Leapfrog.NANOVG.drawLine(0, centerY, screenWidth, centerY, CENTER_SNAP_COLOR, SNAP_LINE_WIDTH * 1.5f);

            float elementY = (float)currentElement.getPosition().y;
            float elementHeight = (float)(currentElement.getSize().y * currentElement.getScale());
            float elementCenterY = elementY + elementHeight / 2.0f;

            Leapfrog.NANOVG.drawLine(elementY - 5, elementCenterY, elementY + elementHeight + 5, elementCenterY, CENTER_SNAP_COLOR, SNAP_LINE_WIDTH);
        }

        if (centerSnapType == CenterSnapType.VERTICAL_CENTER) {
            float centerX = screenWidth / 2.0f;
            Leapfrog.NANOVG.drawLine(centerX, 0, centerX, screenHeight, CENTER_SNAP_COLOR, SNAP_LINE_WIDTH * 1.5f);

            float elementX = (float)currentElement.getPosition().x;
            float elementY = (float)currentElement.getPosition().y;
            float elementWidth = (float)(currentElement.getSize().x * currentElement.getScale());
            float elementHeight = (float)(currentElement.getSize().y * currentElement.getScale());
            float elementCenterX = elementX + elementWidth / 2.0f;

            Leapfrog.NANOVG.drawLine(elementCenterX, elementY - 5, elementCenterX, elementY + elementHeight + 5, CENTER_SNAP_COLOR, SNAP_LINE_WIDTH);
        }
    }

    /**
     * Renders stacking guides to show where elements will snap together
     */
    private void renderStackingGuidesNanoVG() {
        if (currentElement == null || snapTarget == null || stackDirection == StackDirection.NONE) return;

        Vec2d targetPos = snapTarget.getPosition();
        Vec2d targetSize = snapTarget.getSize();
        double targetScale = snapTarget.getScale();

        float targetWidth = (float)(targetSize.x * targetScale);
        float targetHeight = (float)(targetSize.y * targetScale);

        float guideX = (float)targetPos.x;
        float guideY = (float)targetPos.y;
        float guideWidth = targetWidth;
        float guideHeight = targetHeight;

        switch (stackDirection) {
            case ABOVE:
                guideY -= 2;
                guideHeight = 2;
                break;
            case BELOW:
                guideY += targetHeight;
                guideHeight = 2;
                break;
            case LEFT:
                guideX -= 2;
                guideWidth = 2;
                break;
            case RIGHT:
                guideX += targetWidth;
                guideWidth = 2;
                break;
        }

        Leapfrog.NANOVG.drawRoundedRect(guideX, guideY, guideWidth, guideHeight, 1.0f, STACKING_GUIDE_COLOR);
    }

    /**
     * Renders the selection box when box selecting
     */
    private void renderSelectionBoxNanoVG() {
        if (!isBoxSelecting) return;

        float minX = (float)Math.min(selectionStart.x, selectionEnd.x);
        float maxX = (float)Math.max(selectionStart.x, selectionEnd.x);
        float minY = (float)Math.min(selectionStart.y, selectionEnd.y);
        float maxY = (float)Math.max(selectionStart.y, selectionEnd.y);

        float width = maxX - minX;
        float height = maxY - minY;

        if (width > 2 && height > 2) {
            Leapfrog.NANOVG.drawRect(minX, minY, width, height, SELECTION_BOX_COLOR);
            Leapfrog.NANOVG.drawRectOutline(minX, minY, width, height, SELECTION_BORDER_COLOR, 1.0f);
        }
    }

    /**
     * Renders selection indicators around selected elements
     */
    private void renderSelectedElementsNanoVG() {
        for (Element element : selectedElements) {
            Vec2d pos = element.getPosition();
            Vec2d size = element.getSize();
            double scale = element.getScale();

            float x = (float)pos.x - 1;
            float y = (float)pos.y - 1;
            float width = (float)(size.x * scale) + 2;
            float height = (float)(size.y * scale) + 2;

            Leapfrog.NANOVG.drawRoundedRectOutline(x, y, width, height, 2.0f, SELECTION_BORDER_COLOR, 1.5f);
        }
    }

    /**
     * Renders a vertical alignment snap line using NanoVG
     */
    private void renderVerticalSnapLine() {
        float x = (float) currentElement.getPosition().x;
        float y1 = (float) Math.min(
                currentElement.getPosition().y,
                snapTarget.getPosition().y
        ) - 8;
        float y2 = (float) Math.max(
                currentElement.getPosition().y + currentElement.getSize().y * currentElement.getScale(),
                snapTarget.getPosition().y + snapTarget.getSize().y * snapTarget.getScale()
        ) + 8;

        Leapfrog.NANOVG.drawLine(x, y1, x, y2, SNAP_LINE_COLOR, SNAP_LINE_WIDTH);
        drawLineCaps(x, y1, x, y2, true);
    }

    /**
     * Renders a horizontal alignment snap line using NanoVG
     */
    private void renderHorizontalSnapLine() {
        float y = (float) currentElement.getPosition().y;
        float x1 = (float) Math.min(
                currentElement.getPosition().x,
                snapTarget.getPosition().x
        ) - 8;
        float x2 = (float) Math.max(
                currentElement.getPosition().x + currentElement.getSize().x * currentElement.getScale(),
                snapTarget.getPosition().x + snapTarget.getSize().x * snapTarget.getScale()
        ) + 8;

        Leapfrog.NANOVG.drawLine(x1, y, x2, y, SNAP_LINE_COLOR, SNAP_LINE_WIDTH);
        drawLineCaps(x1, y, x2, y, false);
    }

    /**
     * Draws subtle end caps on snap lines for better visual definition
     */
    private void drawLineCaps(float x1, float y1, float x2, float y2, boolean isVertical) {
        Color capColor = new Color(SNAP_LINE_COLOR.getRed(), SNAP_LINE_COLOR.getGreen(),
                SNAP_LINE_COLOR.getBlue(), SNAP_LINE_COLOR.getAlpha() + 40);
        float capSize = 3.0f;

        if (isVertical) {
            Leapfrog.NANOVG.drawLine(x1 - capSize, y1, x1 + capSize, y1, capColor, SNAP_LINE_WIDTH * 1.2f);
            Leapfrog.NANOVG.drawLine(x2 - capSize, y2, x2 + capSize, y2, capColor, SNAP_LINE_WIDTH * 1.2f);
        } else {
            Leapfrog.NANOVG.drawLine(x1, y1 - capSize, x1, y1 + capSize, capColor, SNAP_LINE_WIDTH * 1.2f);
            Leapfrog.NANOVG.drawLine(x2, y2 - capSize, x2, y2 + capSize, capColor, SNAP_LINE_WIDTH * 1.2f);
        }
    }

    /**
     * Fallback rendering using standard Minecraft rendering when NanoVG is unavailable
     */
    private void renderWithFallback(MatrixStack matrices) {
        renderSnapLinesFallback(matrices);
        renderSelectionBoxFallback(matrices);
        renderSelectedElementsFallback(matrices);
        renderCenterSnapFallback(matrices);
    }

    /**
     * Fallback snap line rendering
     */
    private void renderSnapLinesFallback(MatrixStack matrices) {
        if (currentElement == null || snapTarget == null || snapAxis == SnapAxis.NONE || snappingToCenter) return;

        if (snapAxis == SnapAxis.VERTICAL) {
            float x = (float) currentElement.getPosition().x;
            float y1 = (float) Math.min(
                    currentElement.getPosition().y,
                    snapTarget.getPosition().y
            ) - 5;
            float y2 = (float) Math.max(
                    currentElement.getPosition().y + currentElement.getSize().y * currentElement.getScale(),
                    snapTarget.getPosition().y + snapTarget.getSize().y * snapTarget.getScale()
            ) + 5;

            RenderUtil.drawLine(matrices, x, y1, x, y2, SNAP_LINE_WIDTH, SNAP_LINE_COLOR.getRGB());
        } else {
            float y = (float) currentElement.getPosition().y;
            float x1 = (float) Math.min(
                    currentElement.getPosition().x,
                    snapTarget.getPosition().x
            ) - 5;
            float x2 = (float) Math.max(
                    currentElement.getPosition().x + currentElement.getSize().x * currentElement.getScale(),
                    snapTarget.getPosition().x + snapTarget.getSize().x * snapTarget.getScale()
            ) + 5;

            RenderUtil.drawLine(matrices, x1, y, x2, y, SNAP_LINE_WIDTH, SNAP_LINE_COLOR.getRGB());
        }
    }

    /**
     * Fallback center line snapping rendering
     */
    private void renderCenterSnapFallback(MatrixStack matrices) {
        if (!snappingToCenter || currentElement == null || centerSnapType == CenterSnapType.NONE) return;

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        if (centerSnapType == CenterSnapType.HORIZONTAL_CENTER) {
            float centerY = screenHeight / 2.0f;
            RenderUtil.drawLine(matrices, 0, centerY, screenWidth, centerY, SNAP_LINE_WIDTH * 1.5f, CENTER_SNAP_COLOR.getRGB());
        }

        if (centerSnapType == CenterSnapType.VERTICAL_CENTER) {
            float centerX = screenWidth / 2.0f;
            RenderUtil.drawLine(matrices, centerX, 0, centerX, screenHeight, SNAP_LINE_WIDTH * 1.5f, CENTER_SNAP_COLOR.getRGB());
        }
    }

    /**
     * Fallback selection box rendering
     */
    private void renderSelectionBoxFallback(MatrixStack matrices) {
        if (!isBoxSelecting) return;

        float minX = (float)Math.min(selectionStart.x, selectionEnd.x);
        float maxX = (float)Math.max(selectionStart.x, selectionEnd.x);
        float minY = (float)Math.min(selectionStart.y, selectionEnd.y);
        float maxY = (float)Math.max(selectionStart.y, selectionEnd.y);

        if (maxX - minX > 2 && maxY - minY > 2) {
            RenderUtil.drawRect(matrices, minX, minY, maxX, maxY, SELECTION_BOX_COLOR.getRGB());
        }
    }

    /**
     * Fallback selected elements rendering
     */
    private void renderSelectedElementsFallback(MatrixStack matrices) {
        for (Element element : selectedElements) {
            Vec2d pos = element.getPosition();
            Vec2d size = element.getSize();
            double scale = element.getScale();

            float x = (float)pos.x - 1;
            float y = (float)pos.y - 1;
            float width = (float)(size.x * scale) + 2;
            float height = (float)(size.y * scale) + 2;

            RenderUtil.drawLine(matrices, x, y, x + width, y, 1.5f, SELECTION_BORDER_COLOR.getRGB());
            RenderUtil.drawLine(matrices, x + width, y, x + width, y + height, 1.5f, SELECTION_BORDER_COLOR.getRGB());
            RenderUtil.drawLine(matrices, x + width, y + height, x, y + height, 1.5f, SELECTION_BORDER_COLOR.getRGB());
            RenderUtil.drawLine(matrices, x, y + height, x, y, 1.5f, SELECTION_BORDER_COLOR.getRGB());
        }
    }

    public void reset() {
        currentElement = null;
        snapTarget = null;
        snapAxis = SnapAxis.NONE;
        stackDirection = StackDirection.NONE;
        snappingToCenter = false;
        centerSnapType = CenterSnapType.NONE;
    }

    /**
     * Enhanced snapping system that handles alignment, stacking, and center line snapping
     */
    public Vec2d handleSnapping(Element draggedElement, List<Element> elements, double mouseX, double mouseY) {
        if (draggedElement == null || draggedElement.isLocked()) return new Vec2d(mouseX, mouseY);

        double dragOffsetX = draggedElement.getDrag().dragPositions.x;
        double dragOffsetY = draggedElement.getDrag().dragPositions.y;

        double proposedX = mouseX - dragOffsetX;
        double proposedY = mouseY - dragOffsetY;

        double bestSnapX = proposedX;
        double bestSnapY = proposedY;
        double closestSnapDistance = SNAP_THRESHOLD;

        currentElement = draggedElement;
        snapTarget = null;
        snapAxis = SnapAxis.NONE;
        stackDirection = StackDirection.NONE;
        snappingToCenter = false;
        centerSnapType = CenterSnapType.NONE;

        Vec2d centerResult = checkCenterSnapping(draggedElement, proposedX, proposedY);
        if (centerResult != null) {
            return centerResult;
        }

        for (Element other : elements) {
            if (other == draggedElement || !other.isToggled() || other.isLocked()) continue;

            Vec2d result = checkAlignment(draggedElement, other, proposedX, proposedY, closestSnapDistance);
            if (result != null) {
                bestSnapX = result.x;
                bestSnapY = result.y;
                closestSnapDistance = Math.min(
                        Math.abs(proposedX - result.x),
                        Math.abs(proposedY - result.y)
                );
                snapTarget = other;
            }

            Vec2d stackResult = checkStacking(draggedElement, other, proposedX, proposedY, closestSnapDistance);
            if (stackResult != null) {
                bestSnapX = stackResult.x;
                bestSnapY = stackResult.y;
                closestSnapDistance = Math.min(
                        Math.abs(proposedX - stackResult.x),
                        Math.abs(proposedY - stackResult.y)
                );
                snapTarget = other;
            }
        }

        return new Vec2d(bestSnapX, bestSnapY);
    }

    /**
     * Checks for snapping to screen center lines
     */
    private Vec2d checkCenterSnapping(Element draggedElement, double proposedX, double proposedY) {
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        double elementWidth = draggedElement.getSize().x * draggedElement.getScale();
        double elementHeight = draggedElement.getSize().y * draggedElement.getScale();

        double elementCenterX = proposedX + elementWidth / 2.0;
        double elementCenterY = proposedY + elementHeight / 2.0;

        double screenCenterX = screenWidth / 2.0;
        double screenCenterY = screenHeight / 2.0;

        boolean snapToVerticalCenter = Math.abs(elementCenterX - screenCenterX) < CENTER_SNAP_THRESHOLD;
        boolean snapToHorizontalCenter = Math.abs(elementCenterY - screenCenterY) < CENTER_SNAP_THRESHOLD;

        if (snapToVerticalCenter && snapToHorizontalCenter) {
            snappingToCenter = true;
            centerSnapType = CenterSnapType.VERTICAL_CENTER;
            return new Vec2d(screenCenterX - elementWidth / 2.0, screenCenterY - elementHeight / 2.0);
        } else if (snapToVerticalCenter) {
            snappingToCenter = true;
            centerSnapType = CenterSnapType.VERTICAL_CENTER;
            return new Vec2d(screenCenterX - elementWidth / 2.0, proposedY);
        } else if (snapToHorizontalCenter) {
            snappingToCenter = true;
            centerSnapType = CenterSnapType.HORIZONTAL_CENTER;
            return new Vec2d(proposedX, screenCenterY - elementHeight / 2.0);
        }

        return null;
    }

    /**
     * Checks for alignment snapping opportunities between two elements
     */
    private Vec2d checkAlignment(Element draggedElement, Element other, double proposedX, double proposedY, double currentBest) {
        double[] xAlignments = {
                other.getPosition().x,
                other.getPosition().x + other.getSize().x * other.getScale() - draggedElement.getSize().x * draggedElement.getScale(),
                other.getPosition().x + (other.getSize().x * other.getScale() - draggedElement.getSize().x * draggedElement.getScale()) / 2
        };

        double[] yAlignments = {
                other.getPosition().y,
                other.getPosition().y + other.getSize().y * other.getScale() - draggedElement.getSize().y * draggedElement.getScale(),
                other.getPosition().y + (other.getSize().y * other.getScale() - draggedElement.getSize().y * draggedElement.getScale()) / 2
        };

        for (double x : xAlignments) {
            double distance = Math.abs(proposedX - x);
            if (distance < currentBest) {
                snapAxis = SnapAxis.VERTICAL;
                return new Vec2d(x, proposedY);
            }
        }

        for (double y : yAlignments) {
            double distance = Math.abs(proposedY - y);
            if (distance < currentBest) {
                snapAxis = SnapAxis.HORIZONTAL;
                return new Vec2d(proposedX, y);
            }
        }

        return null;
    }

    /**
     * Checks for stacking snapping opportunities where elements can snap together edge to edge
     */
    private Vec2d checkStacking(Element draggedElement, Element other, double proposedX, double proposedY, double currentBest) {
        Vec2d otherPos = other.getPosition();
        Vec2d otherSize = other.getSize();
        double otherScale = other.getScale();
        Vec2d draggedSize = draggedElement.getSize();
        double draggedScale = draggedElement.getScale();

        double otherRight = otherPos.x + otherSize.x * otherScale;
        double otherBottom = otherPos.y + otherSize.y * otherScale;
        double draggedWidth = draggedSize.x * draggedScale;
        double draggedHeight = draggedSize.y * draggedScale;

        double stackAboveY = otherPos.y - draggedHeight;
        double stackBelowY = otherBottom;
        double stackLeftX = otherPos.x - draggedWidth;
        double stackRightX = otherRight;

        if (Math.abs(proposedY - stackAboveY) < STACKING_SNAP_DISTANCE &&
                Math.abs(proposedX - otherPos.x) < SNAP_THRESHOLD) {
            stackDirection = StackDirection.ABOVE;
            return new Vec2d(otherPos.x, stackAboveY);
        }

        if (Math.abs(proposedY - stackBelowY) < STACKING_SNAP_DISTANCE &&
                Math.abs(proposedX - otherPos.x) < SNAP_THRESHOLD) {
            stackDirection = StackDirection.BELOW;
            return new Vec2d(otherPos.x, stackBelowY);
        }

        if (Math.abs(proposedX - stackLeftX) < STACKING_SNAP_DISTANCE &&
                Math.abs(proposedY - otherPos.y) < SNAP_THRESHOLD) {
            stackDirection = StackDirection.LEFT;
            return new Vec2d(stackLeftX, otherPos.y);
        }

        if (Math.abs(proposedX - stackRightX) < STACKING_SNAP_DISTANCE &&
                Math.abs(proposedY - otherPos.y) < SNAP_THRESHOLD) {
            stackDirection = StackDirection.RIGHT;
            return new Vec2d(stackRightX, otherPos.y);
        }

        return null;
    }

    /**
     * Moves all selected elements by the specified offset
     */
    public void moveSelectedElements(Vec2d offset) {
        for (Element element : selectedElements) {
            if (element.isLocked()) continue;
            Vec2d newPos = element.getPosition().add(offset);
            element.setPosition(newPos);
        }
    }

    public boolean isBoxSelecting() {
        return isBoxSelecting;
    }

    public Set<Element> getSelectedElements() {
        return new HashSet<>(selectedElements);
    }

    public void clearSelection() {
        selectedElements.clear();
    }

    public void addToSelection(Element element) {
        if (element != null && !element.isLocked()) {
            selectedElements.add(element);
        }
    }

    public void removeFromSelection(Element element) {
        selectedElements.remove(element);
    }

    public boolean isSelected(Element element) {
        return selectedElements.contains(element);
    }
}