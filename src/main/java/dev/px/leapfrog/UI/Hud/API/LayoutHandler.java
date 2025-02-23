package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.List;

public class LayoutHandler implements Global {
    private static final double SNAP_THRESHOLD = 10.0;
    private static final int SNAP_LINE_COLOR = 0x4FFFFFFF; // Semi-transparent white
    private static final float SNAP_LINE_WIDTH = 1.0f;

    private final List<Element> elements;
    private SnapInfo currentSnap; // Store current snap information

    public static class SnapInfo {
        public boolean snapX;
        public boolean snapY;
        public float snapLineX;
        public float snapLineY;
        public float snapLineLength;

        public SnapInfo() {
            this.reset();
        }

        public void reset() {
            this.snapX = false;
            this.snapY = false;
            this.snapLineX = 0;
            this.snapLineY = 0;
            this.snapLineLength = 0;
        }
    }

    public LayoutHandler() {
        this.elements = new ArrayList<>();
        this.currentSnap = new SnapInfo();
    }

    public Vec2d checkSnap(Element currentElement, float mouseX, float mouseY) {
        float snapX = mouseX - (float) currentElement.getDrag().dragPositions.getX();
        float snapY = mouseY - (float) currentElement.getDrag().dragPositions.getY();

        // Reset snap info
        currentSnap.reset();

        if (currentElement.isDragging()) {
            for (Element other : elements) {
                if (other == currentElement) continue;

                // Check X-axis alignment
                if (Math.abs(other.getPosition().x - snapX) < SNAP_THRESHOLD) {
                    snapX = (float) other.getPosition().x;
                    currentSnap.snapX = true;
                    currentSnap.snapLineX = snapX;
                    currentSnap.snapLineLength = mc.getWindow().getScaledHeight();
                }

                // Check right edge alignment
                float thisRight = snapX + (float) currentElement.getSize().x;
                float otherRight = (float) other.getPosition().x + (float) other.getSize().x;
                if (Math.abs(otherRight - thisRight) < SNAP_THRESHOLD) {
                    snapX = (float) otherRight - (float) currentElement.getSize().x;
                    currentSnap.snapX = true;
                    currentSnap.snapLineX = otherRight;
                    currentSnap.snapLineLength = mc.getWindow().getScaledHeight();
                }

                // Check Y-axis alignment
                if (Math.abs(other.getPosition().y - snapY) < SNAP_THRESHOLD) {
                    snapY = (float) other.getPosition().y;
                    currentSnap.snapY = true;
                    currentSnap.snapLineY = snapY;
                    currentSnap.snapLineLength = mc.getWindow().getScaledWidth();
                }

                // Check bottom edge alignment
                double thisBottom = snapY + currentElement.getSize().y;
                double otherBottom = other.getPosition().y + other.getSize().y;
                if (Math.abs(otherBottom - thisBottom) < SNAP_THRESHOLD) {
                    snapY = (float) otherBottom - (float) currentElement.getSize().y;
                    currentSnap.snapY = true;
                    currentSnap.snapLineY = (float) otherBottom;
                    currentSnap.snapLineLength = mc.getWindow().getScaledWidth();
                }
            }
        }

        return new Vec2d(snapX, snapY);
    }

    public void renderSnapLines(MatrixStack matrices) {
        if (currentSnap.snapX) {
            RenderUtil.drawLine(
                    matrices,
                    currentSnap.snapLineX,
                    0,
                    currentSnap.snapLineX,
                    currentSnap.snapLineLength,
                    SNAP_LINE_WIDTH,
                    SNAP_LINE_COLOR
            );
        }
        if (currentSnap.snapY) {
            RenderUtil.drawLine(
                    matrices,
                    0,
                    currentSnap.snapLineY,
                    currentSnap.snapLineLength,
                    currentSnap.snapLineY,
                    SNAP_LINE_WIDTH,
                    SNAP_LINE_COLOR
            );
        }
    }

    public void addElement(Element element) {
        elements.add(element);
    }

    public void removeElement(Element element) {
        elements.remove(element);
    }

    public List<Element> getElements() {
        return elements;
    }
}