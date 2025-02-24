package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.util.List;

public class LayoutHandler implements Global {

    private static final double SNAP_THRESHOLD = 5.0;
    private static final int SNAP_LINE_COLOR = 0x4FFFFFFF;
    private static final float SNAP_LINE_WIDTH = 1.0f;

    private Element currentElement;
    private Element snapTarget;
    private SnapAxis snapAxis;

    private enum SnapAxis {
        HORIZONTAL,
        VERTICAL,
        NONE
    }

    private double checkVerticalSnap(Element dragged, Element target, double proposedX) {
        double draggedLeft = proposedX;
        double draggedRight = proposedX + dragged.getSize().x * dragged.getScale();
        double draggedCenter = draggedLeft + (draggedRight - draggedLeft) / 2;

        double targetLeft = target.getPosition().x;
        double targetRight = targetLeft + target.getSize().x * target.getScale();
        double targetCenter = targetLeft + (targetRight - targetLeft) / 2;

        return Math.min(
                Math.min(Math.abs(draggedLeft - targetLeft), Math.abs(draggedRight - targetRight)),
                Math.abs(draggedCenter - targetCenter)
        );
    }

    private double checkHorizontalSnap(Element dragged, Element target, double proposedY) {
        double draggedTop = proposedY;
        double draggedBottom = proposedY + dragged.getSize().y * dragged.getScale();
        double draggedCenter = draggedTop + (draggedBottom - draggedTop) / 2;

        double targetTop = target.getPosition().y;
        double targetBottom = targetTop + target.getSize().y * target.getScale();
        double targetCenter = targetTop + (targetBottom - targetTop) / 2;

        return Math.min(
                Math.min(Math.abs(draggedTop - targetTop), Math.abs(draggedBottom - targetBottom)),
                Math.abs(draggedCenter - targetCenter)
        );
    }

    public void renderSnapLines(MatrixStack matrices) {
        if (currentElement == null || snapTarget == null || snapAxis == SnapAxis.NONE) return;

        if (snapAxis == SnapAxis.VERTICAL) {
            // Draw vertical alignment line
            float x = (float) currentElement.getPosition().x;
            float y1 = (float) Math.min(
                    currentElement.getPosition().y,
                    snapTarget.getPosition().y
            ) - 5;
            float y2 = (float) Math.max(
                    currentElement.getPosition().y + currentElement.getSize().y,
                    snapTarget.getPosition().y + snapTarget.getSize().y
            ) + 5;

            RenderUtil.drawLine(matrices, x, y1, x, y2, SNAP_LINE_WIDTH, SNAP_LINE_COLOR);
        } else {
            // Draw horizontal alignment line
            float y = (float) currentElement.getPosition().y;
            float x1 = (float) Math.min(
                    currentElement.getPosition().x,
                    snapTarget.getPosition().x
            ) - 5;
            float x2 = (float) Math.max(
                    currentElement.getPosition().x + currentElement.getSize().x,
                    snapTarget.getPosition().x + snapTarget.getSize().x
            ) + 5;

            RenderUtil.drawLine(matrices, x1, y, x2, y, SNAP_LINE_WIDTH, SNAP_LINE_COLOR);
        }
    }

    public void reset() {
        currentElement = null;
        snapTarget = null;
        snapAxis = SnapAxis.NONE;
    }

    public Vec2d handleSnapping(Element draggedElement, List<Element> elements, double mouseX, double mouseY) {
        if (draggedElement == null) return new Vec2d(mouseX, mouseY);

        double dragOffsetX = draggedElement.getDrag().dragPositions.x;
        double dragOffsetY = draggedElement.getDrag().dragPositions.y;

        // Calculate proposed position
        double proposedX = mouseX - dragOffsetX;
        double proposedY = mouseY - dragOffsetY;

        double bestSnapX = proposedX;
        double bestSnapY = proposedY;
        double closestSnapDistance = SNAP_THRESHOLD;

        currentElement = draggedElement;
        snapTarget = null;
        snapAxis = SnapAxis.NONE;

        for (Element other : elements) {
            if (other == draggedElement || !other.isToggled()) continue;

            // Check left/right alignment
            double[] xAlignments = {
                    other.getPosition().x,  // Left align
                    other.getPosition().x + other.getSize().x - draggedElement.getSize().x,  // Right align
                    other.getPosition().x + (other.getSize().x - draggedElement.getSize().x) / 2  // Center align
            };

            // Check top/bottom alignment
            double[] yAlignments = {
                    other.getPosition().y,  // Top align
                    other.getPosition().y + other.getSize().y - draggedElement.getSize().y,  // Bottom align
                    other.getPosition().y + (other.getSize().y - draggedElement.getSize().y) / 2  // Center align
            };

            // Check X alignments
            for (double x : xAlignments) {
                double distance = Math.abs(proposedX - x);
                if (distance < closestSnapDistance) {
                    closestSnapDistance = distance;
                    bestSnapX = x;
                    bestSnapY = proposedY;  // Keep current Y
                    snapTarget = other;
                    snapAxis = SnapAxis.VERTICAL;
                }
            }

            // Check Y alignments
            for (double y : yAlignments) {
                double distance = Math.abs(proposedY - y);
                if (distance < closestSnapDistance) {
                    closestSnapDistance = distance;
                    bestSnapX = proposedX;  // Keep current X
                    bestSnapY = y;
                    snapTarget = other;
                    snapAxis = SnapAxis.HORIZONTAL;
                }
            }
        }

        return new Vec2d(bestSnapX, bestSnapY);
    }


    private double getSnappedX(Element dragged, Element target, double proposedX) {
        double draggedWidth = dragged.getSize().x;  // Remove scale here
        double targetWidth = target.getSize().x;    // Remove scale here
        double targetLeft = target.getPosition().x;
        double targetRight = targetLeft + targetWidth;
        double targetCenter = targetLeft + targetWidth / 2;

        // Calculate distances to each snap point
        double leftDistance = Math.abs(proposedX - targetLeft);
        double rightDistance = Math.abs(proposedX + draggedWidth - targetRight);
        double centerDistance = Math.abs((proposedX + draggedWidth/2) - targetCenter);

        if (leftDistance <= rightDistance && leftDistance <= centerDistance) {
            return targetLeft;
        } else if (rightDistance <= leftDistance && rightDistance <= centerDistance) {
            return targetRight - draggedWidth;
        } else {
            return targetCenter - draggedWidth/2;
        }
    }

    private double getSnappedY(Element dragged, Element target, double proposedY) {
        double draggedHeight = dragged.getSize().y;  // Remove scale here
        double targetHeight = target.getSize().y;    // Remove scale here
        double targetTop = target.getPosition().y;
        double targetBottom = targetTop + targetHeight;
        double targetCenter = targetTop + targetHeight / 2;

        // Calculate distances to each snap point
        double topDistance = Math.abs(proposedY - targetTop);
        double bottomDistance = Math.abs(proposedY + draggedHeight - targetBottom);
        double centerDistance = Math.abs((proposedY + draggedHeight/2) - targetCenter);

        if (topDistance <= bottomDistance && topDistance <= centerDistance) {
            return targetTop;
        } else if (bottomDistance <= topDistance && bottomDistance <= centerDistance) {  // Fixed here
            return targetBottom - draggedHeight;
        } else {
            return targetCenter - draggedHeight/2;
        }
    }
}