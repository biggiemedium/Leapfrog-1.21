package dev.px.leapfrog.UI.Hud;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Interfaces.Toggleable;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public abstract class Element implements Global {

    protected Vec2d position;
    protected Vec2d dimensions;
    protected String name;
    protected boolean visible;
    protected LayoutType layout;
    protected Anchor anchor;
    protected boolean resizable;

    public Element() {
        ElementInterface annotation = getClass().getAnnotation(ElementInterface.class);
        if (annotation != null) {
            this.name = annotation.name();
            this.position = new Vec2d(annotation.x(), annotation.y());
            this.dimensions = new Vec2d(annotation.width(), annotation.height());
            this.layout = annotation.layout();
            this.anchor = annotation.anchor();
            this.resizable = annotation.resizable();
            this.visible = annotation.visible();
        } else {
            throw new RuntimeException("No ElementInterface annotation in class " + this.getClass().getName());
        }
    }

    public abstract void render(Vec2d mousePos, float partialTicks);

    public Vec2d getPosition() {
        return position;
    }

    public void setPosition(Vec2d position) {
        this.position = position;
    }

    public Vec2d getDimensions() {
        return dimensions;
    }

    public void setDimensions(Vec2d dimensions) {
        if (resizable) {
            this.dimensions = dimensions;
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    protected void updatePosition() {
        Vec2d screenDimensions = getScreenDimensions();

        switch (anchor) {
            case TOP_LEFT:
                // Default
                break;
            case TOP_RIGHT:
                position = new Vec2d(screenDimensions.x - dimensions.x - position.x, position.y);
                break;
            case BOTTOM_LEFT:
                position = new Vec2d(position.x, screenDimensions.y - dimensions.y - position.y);
                break;
            case BOTTOM_RIGHT:
                position = new Vec2d(screenDimensions.x - dimensions.x - position.x,
                        screenDimensions.y - dimensions.y - position.y);
                break;
            case CENTER:
                position = new Vec2d((screenDimensions.x - dimensions.x) / 2 + position.x,
                        (screenDimensions.y - dimensions.y) / 2 + position.y);
                break;
        }
    }

    protected Vec2d getScreenDimensions() {

        return new Vec2d(mc.getWindow().getWidth(), mc.getWindow().getHeight());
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
