package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.Hud.HUDScreen;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public abstract class Element extends SettingHolder implements Global {

    private String name, description;
    private Vec2d position, size;
    private Anchor defaultPosition;
    private Draggable drag;
    private float scale;
    protected FontRenderer HUDFont = FontUtil.regular18;

    private static final float SCALE_FACTOR = 0.1f; // 10% scale change per scroll
    private static final float MIN_SCALE = 0.5f;
    private static final float MAX_SCALE = 2.0f;

    public Element() {
        if(this.getClass().isAnnotationPresent(ElementInterface.class)) {
            this.name = getInterface().name();
            this.description = getInterface().description();
            this.position = new Vec2d(getInterface().x(), getInterface().y());
            this.size = new Vec2d(HUDFont.getStringWidth(description), HUDFont.getFontHeight(description));
            this.defaultPosition = getInterface().anchor();
            this.drag = new Draggable();
            this.scale = 1.0f;
            this.toggled = true;
        } else {
            throw new RuntimeException("No annotation in " + this.name);
        }
    }

    public abstract void render(MatrixStack matrices, double mouseX, double mouseY, float delta);

    public void renderWithScale(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (!isToggled()) return;

        matrices.push();

        // Draw edit mode rectangle if in HUD screen first (BEFORE scaling)
        if (mc.currentScreen instanceof HUDScreen) {
            drawEditingRect(matrices);
        }

        // Apply scaling transformation
        matrices.translate(position.x, position.y, 0);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-position.x, -position.y, 0);

        // Call the abstract render method
        render(matrices, mouseX, mouseY, delta);

        matrices.pop();
    }

    private void drawEditingRect(MatrixStack matrices) {
        float x = (float) position.x;
        float y = (float) position.y;
        float width = (float) size.x;  // Remove scale here since it's applied later
        float height = (float) size.y; // Remove scale here since it's applied later

        // Draw semi-transparent background
        RenderUtil.drawRect(
                matrices,
                x - 2,
                y - 2,
                x + width + 2,
                y + height + 2,
                0x1FFFFFFF
        );

        // Draw white border lines
        RenderUtil.drawLine(matrices, x - 2, y - 2, x + width + 2, y - 2, 1.0f, 0xFFFFFFFF);
        RenderUtil.drawLine(matrices, x - 2, y + height + 2, x + width + 2, y + height + 2, 1.0f, 0xFFFFFFFF);
        RenderUtil.drawLine(matrices, x - 2, y - 2, x - 2, y + height + 2, 1.0f, 0xFFFFFFFF);
        RenderUtil.drawLine(matrices, x + width + 2, y - 2, x + width + 2, y + height + 2, 1.0f, 0xFFFFFFFF);
    }

    public void handleInput(double mouseX, double mouseY, int button) {
        if (!(mc.currentScreen instanceof HUDScreen)) return;

        if (isHovered(mouseX, mouseY)) {
            if (button == 0) {
                drag.dragging = true;
                drag.setDragPositions(new Vec2d(
                        mouseX - position.x,
                        mouseY - position.y
                ));
            } else if (button == 1) {
                this.toggle();
            }
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!(mc.currentScreen instanceof HUDScreen)) return;

        if (isHovered(mouseX, mouseY)) {
            if (button == 0) {
                drag.dragging = true;
                // Store the exact offset from mouse to element position
                drag.setDragPositions(new Vec2d(
                        mouseX - getPosition().x,
                        mouseY - getPosition().y
                ));
            } else if (button == 1) {
                this.toggle();
            }
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && drag.isDragging()) {
            drag.dragging = false;
        }
    }

    public void handleScroll(double amount) {
        if (mc.currentScreen instanceof HUDScreen && isHovered(mc.mouse.getX(), mc.mouse.getY())) {
            // Calculate new scale
            float newScale = scale + (float)(amount * SCALE_FACTOR);
            // Clamp scale between MIN_SCALE and MAX_SCALE
            scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));

            // Update size for hit detection
            updateEffectiveSize();
        }
    }

    public void update(double mouseX, double mouseY) {
        if (!getDrag().isDragging()) return;

        // Calculate new position
        double newX = mouseX - getDrag().dragPositions.x;
        double newY = mouseY - getDrag().dragPositions.y;

        // Get the screen bounds
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        // Clamp position to screen bounds
        newX = Math.max(0, Math.min(screenWidth - getSize().x, newX));
        newY = Math.max(0, Math.min(screenHeight - getSize().y, newY));

        // Update position
        setPosition(new Vec2d(newX, newY));
    }

    private void updateEffectiveSize() {
        // Update the effective size based on scale
        Vec2d baseSize = new Vec2d(
                HUDFont.getStringWidth(description),
                HUDFont.getFontHeight(description)
        );
        this.size = new Vec2d(
                baseSize.x * scale,
                baseSize.y * scale
        );
    }

    public boolean isHovered(double mouseX, double mouseY) {
        Vec2d size = getSize();
        double effectiveWidth = Math.max(size.x * scale, 10);
        double effectiveHeight = Math.max(size.y * scale, 10);

        return mouseX >= position.x && mouseX <= position.x + effectiveWidth &&
                mouseY >= position.y && mouseY <= position.y + effectiveHeight;
    }

    public void resetPosition() {
        setPosition(new Vec2d(getInterface().x(), getInterface().y()));
    }

    public ElementInterface getInterface() {
        return this.getClass().getAnnotation(ElementInterface.class);
    }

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

    public float getScale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
        updateEffectiveSize();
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