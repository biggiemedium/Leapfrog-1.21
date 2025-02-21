package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public abstract class Element implements Global {

    protected final String name;
    protected boolean visible;
    protected boolean resizable;

    // Layout
    protected Vec2d position;
    protected Vec2d dimensions;
    protected LayoutType layout;
    protected Anchor anchor;

    // Snapping
    protected Element snapTarget;
    protected SnapDirection snapDirection;
    protected static final float SNAP_THRESHOLD = 10.0f;

    protected Element() {
        ElementInterface annotation = getClass().getAnnotation(ElementInterface.class);
        if (annotation == null) {
            throw new RuntimeException("No ElementInterface annotation in class " + this.getClass().getName());
        }

        this.name = annotation.name();
        this.visible = annotation.visible();
        this.resizable = annotation.resizable();

        this.position = new Vec2d(annotation.x(), annotation.y());
        this.dimensions = new Vec2d(annotation.width(), annotation.height());
        this.layout = annotation.layout();
        this.anchor = annotation.anchor();

        this.snapTarget = null;
        this.snapDirection = null;
    }

    public abstract void render(Vec2d mousePos, float partialTicks);

    public Vec2d getPosition() {
        return position;
    }

    public void setPosition(Vec2d newPosition) {
        this.position = newPosition;
        handleSnapping();
    }

    protected void updatePosition() {
        Vec2d screenDim = getScreenDimensions();

        switch (anchor) {
            case TOP_LEFT -> {} // Default position
            case TOP_RIGHT -> position = new Vec2d(
                    screenDim.x - dimensions.x - position.x,
                    position.y
            );
            case BOTTOM_LEFT -> position = new Vec2d(
                    position.x,
                    screenDim.y - dimensions.y - position.y
            );
            case BOTTOM_RIGHT -> position = new Vec2d(
                    screenDim.x - dimensions.x - position.x,
                    screenDim.y - dimensions.y - position.y
            );
            case CENTER -> position = new Vec2d(
                    (screenDim.x - dimensions.x) / 2 + position.x,
                    (screenDim.y - dimensions.y) / 2 + position.y
            );
        }
    }

    public Vec2d getDimensions() {
        return dimensions;
    }

    public void setDimensions(Vec2d newDimensions) {
        if (resizable) {
            this.dimensions = newDimensions;
            handleSnapping();
        }
    }

    protected Vec2d getScreenDimensions() {
        return new Vec2d(mc.getWindow().getWidth(), mc.getWindow().getHeight());
    }

    public Element getSnapTarget() {
        return snapTarget;
    }

    public void setSnapTarget(Element target, SnapDirection direction) {
        this.snapTarget = target;
        this.snapDirection = direction;
        if (target != null) {
            snapToTarget();
        }
    }

    private void handleSnapping() {
        updateSnapping();
        if (snapTarget != null) {
            snapToTarget();
        }
    }

    private void updateSnapping() {
        if (snapTarget == null) return;

        Vec2d targetPos = snapTarget.getPosition();
        Vec2d targetDim = snapTarget.getDimensions();
        boolean shouldUnsnap = false;

        shouldUnsnap = switch (snapDirection) {
            case LEFT -> Math.abs((position.x + dimensions.x) - targetPos.x) > SNAP_THRESHOLD;
            case RIGHT -> Math.abs(position.x - (targetPos.x + targetDim.x)) > SNAP_THRESHOLD;
            case TOP -> Math.abs((position.y + dimensions.y) - targetPos.y) > SNAP_THRESHOLD;
            case BOTTOM -> Math.abs(position.y - (targetPos.y + targetDim.y)) > SNAP_THRESHOLD;
        };

        if (shouldUnsnap) {
            snapTarget = null;
            snapDirection = null;
        }
    }

    private void snapToTarget() {
        if (snapTarget == null) return;

        Vec2d targetPos = snapTarget.getPosition();
        Vec2d targetDim = snapTarget.getDimensions();

        position = switch (snapDirection) {
            case LEFT -> new Vec2d(targetPos.x - dimensions.x, position.y);
            case RIGHT -> new Vec2d(targetPos.x + targetDim.x, position.y);
            case TOP -> new Vec2d(position.x, targetPos.y - dimensions.y);
            case BOTTOM -> new Vec2d(position.x, targetPos.y + targetDim.y);
        };
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public void toggle() {
        this.visible = !this.visible;
    }

    public boolean isResizable() {
        return resizable;
    }

    public boolean isHovered(Vec2d mousePos) {
        return mousePos.x >= position.x &&
                mousePos.x <= position.x + dimensions.x &&
                mousePos.y >= position.y &&
                mousePos.y <= position.y + dimensions.y;
    }

    public String getName() {
        return name;
    }

    public LayoutType getLayout() {
        return layout;
    }

    public void setLayout(LayoutType layout) {
        this.layout = layout;
    }

    public Anchor getAnchor() {
        return anchor;
    }

    public void setAnchor(Anchor anchor) {
        this.anchor = anchor;
        updatePosition();
    }

    public enum SnapDirection {
        LEFT, RIGHT, TOP, BOTTOM
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface ElementInterface {
        String name();
        float x() default 0f;
        float y() default 0f;
        float width() default 100f;
        float height() default 20f;
        LayoutType layout() default LayoutType.FLOW;
        Anchor anchor() default Anchor.TOP_LEFT;
        boolean resizable() default true;
        boolean visible() default false;
    }
}