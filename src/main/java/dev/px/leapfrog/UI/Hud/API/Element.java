package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Client.ElementManager;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.Containers.ValueHolder;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

import java.awt.Color;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author PX
 * @created 2025-02-22
 */
public abstract class Element extends SettingHolder implements Global {

    private String name, description;
    private Vec2d position, size;
    private Anchor defaultPosition;
    private Draggable drag;
    protected FontRenderer HUDFont = FontUtil.regular24;
    private final ElementManager manager;

    public Element() {
        if(this.getClass().isAnnotationPresent(ElementInterface.class)) {
            this.name = getInterface().name();
            this.description = getInterface().description();
            this.position = new Vec2d(getInterface().x(), getInterface().y());
            this.size = new Vec2d(HUDFont.getStringWidth(description), HUDFont.getFontHeight(description));
            this.defaultPosition = getInterface().anchor();
            this.drag = new Draggable();
            this.manager = Leapfrog.ELEMENT;
            this.toggled = true;
        } else {
            throw new RuntimeException("No annotation in " + this.name);
        }
    }

    public abstract void render(MatrixStack matrices, double mouseX, double mouseY, float delta);

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovered(mouseX, mouseY) && button == 0) {
            drag.dragging = (true);
            drag.setDragPositions(new Vec2d(mouseX - position.x, mouseY - position.y));
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        drag.dragging = (false);
    }

    public void updatePosition(double mouseX, double mouseY) {
        if (drag.isDragging()) {
            Vec2d snappedPos = manager.getLayoutHandler().checkSnap(this, (float) mouseX, (float) mouseY);
            setPosition(snappedPos);
        }
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= position.x && mouseX <= position.x + size.x &&
                mouseY >= position.y && mouseY <= position.y + size.y;
    }

    public void resetPosition() {
        setPosition(new Vec2d(getInterface().x(), getInterface().y()));
    }

    public ElementInterface getInterface() {
        return this.getClass().getAnnotation(ElementInterface.class);
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Vec2d getPosition() {
        return position;
    }

    public void setPosition(Vec2d position) {
        this.position = position;
    }

    public Vec2d getSize() {
        return size;
    }

    protected void setSize(Vec2d size) {
        this.size = size;
    }

    public Anchor getDefaultPosition() {
        return defaultPosition;
    }

    public Draggable getDrag() {
        return drag;
    }

    public boolean isDragging() {
        return drag.isDragging();
    }

    public ElementManager getManager() {
        return manager;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface ElementInterface {
        String name();
        String description() default "No Description...";
        double x() default 0;
        double y() default 0;
        Anchor anchor() default Anchor.TOP_LEFT;
    }
}