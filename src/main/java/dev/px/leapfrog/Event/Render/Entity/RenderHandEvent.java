package dev.px.leapfrog.Event.Render.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;

/**
 * Event fired when rendering a hand item
 */
public class RenderHandEvent extends Event {
    private final Hand hand;
    private final MatrixStack matrices;

    private float xOffset;
    private float yOffset;
    private float zOffset;

    private float angle;
    private float rotationPointX;
    private float rotationPointY;
    private float rotationPointZ;

    private float scaleX;
    private float scaleY;
    private float scaleZ;

    private boolean isPlayerActive;

    public RenderHandEvent(Hand hand, MatrixStack matrices, boolean isPlayerActive) {
        this.hand = hand;
        this.matrices = matrices;
        this.isPlayerActive = isPlayerActive;

        this.scaleX = 1.0f;
        this.scaleY = 1.0f;
        this.scaleZ = 1.0f;
    }

    public Hand getHand() {
        return hand;
    }

    public MatrixStack getMatrices() {
        return matrices;
    }

    public boolean isMainHand() {
        return hand == Hand.MAIN_HAND;
    }

    public boolean isPlayerActive() {
        return isPlayerActive;
    }

    public float getXOffset() {
        return xOffset;
    }

    public void setXOffset(float xOffset) {
        this.xOffset = xOffset;
    }

    public float getYOffset() {
        return yOffset;
    }

    public void setYOffset(float yOffset) {
        this.yOffset = yOffset;
    }

    public float getZOffset() {
        return zOffset;
    }

    public void setZOffset(float zOffset) {
        this.zOffset = zOffset;
    }

    public float getAngle() {
        return angle;
    }

    public void setAngle(float angle) {
        this.angle = angle;
    }

    public float getRotationPointX() {
        return rotationPointX;
    }

    public void setRotationPointX(float rotationPointX) {
        this.rotationPointX = rotationPointX;
    }

    public float getRotationPointY() {
        return rotationPointY;
    }

    public void setRotationPointY(float rotationPointY) {
        this.rotationPointY = rotationPointY;
    }

    public float getRotationPointZ() {
        return rotationPointZ;
    }

    public void setRotationPointZ(float rotationPointZ) {
        this.rotationPointZ = rotationPointZ;
    }

    public float getScaleX() {
        return scaleX;
    }

    public void setScaleX(float scaleX) {
        this.scaleX = scaleX;
    }

    public float getScaleY() {
        return scaleY;
    }

    public void setScaleY(float scaleY) {
        this.scaleY = scaleY;
    }

    public float getScaleZ() {
        return scaleZ;
    }

    public void setScaleZ(float scaleZ) {
        this.scaleZ = scaleZ;
    }
}
