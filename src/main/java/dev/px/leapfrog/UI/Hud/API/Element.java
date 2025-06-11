package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.UI.Hud.HUDScreen;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;

public abstract class Element extends SettingHolder implements Global {

    private String name, description;
    private Vec2d position, size;
    private Anchor defaultPosition;
    private Draggable drag;
    private float scale;
    private boolean locked, background;
    protected FontRenderer HUDFont = FontUtil.regular16;

    private static final float SCALE_FACTOR = 0.1f;
    private static final float MIN_SCALE = 0.5f;
    private static final float MAX_SCALE = 2.0f;

    public BooleanSetting backgroundShader;
    public NumberSetting backgroundAlpha;

    public Element() {
        super();
        if(this.getClass().isAnnotationPresent(ElementInterface.class)) {
            this.name = getInterface().name();
            this.description = getInterface().description();
            this.position = new Vec2d(getInterface().x(), getInterface().y());
            this.size = new Vec2d(HUDFont.getStringWidth(description), HUDFont.getFontHeight(description));
            this.defaultPosition = getInterface().anchor();
            this.drag = new Draggable();
            this.scale = 1.0f;
            this.locked = getInterface().locked();
            this.background = getInterface().background();
            this.backgroundShader = new BooleanSetting("Background", this, true, () -> background);
            this.backgroundAlpha = new NumberSetting("Background Alpha", this, 200, 1, 255, 0, () -> background);
        } else {
            throw new RuntimeException("No annotation in " + this.name);
        }
    }

    public abstract void render(MatrixStack matrices, double mouseX, double mouseY, float delta);

    public void renderWithScale(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (!isToggled()) return;

        matrices.push();

        boolean isInEditMode = (mc.currentScreen instanceof HUDScreen) ||
                (mc.currentScreen instanceof DropdownGUI dropdownGUI &&
                        dropdownGUI.getMasterContainer().getActiveTabIndex() == 1);

        if (isInEditMode) {
            drawEditingRect(matrices);
        }

        matrices.translate(position.x, position.y, 0);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-position.x, -position.y, 0);

        render(matrices, mouseX, mouseY, delta);

        matrices.pop();
    }

    private void drawEditingRect(MatrixStack matrices) {
        float x = (float) position.x;
        float y = (float) position.y;
        float width = (float) (size.x * scale);
        float height = (float) (size.y * scale);

        int borderColor = isLocked() ? 0xFFFF5050 : 0xFFFFFFFF;

        RenderUtil.drawRect(
                matrices,
                x - 2,
                y - 2,
                x + width + 2,
                y + height + 2,
                0x1FFFFFFF
        );

        RenderUtil.drawLine(matrices, x - 2, y - 2, x + width + 2, y - 2, 1.0f, borderColor);
        RenderUtil.drawLine(matrices, x - 2, y + height + 2, x + width + 2, y + height + 2, 1.0f, borderColor);
        RenderUtil.drawLine(matrices, x - 2, y - 2, x - 2, y + height + 2, 1.0f, borderColor);
        RenderUtil.drawLine(matrices, x + width + 2, y - 2, x + width + 2, y + height + 2, 1.0f, borderColor);
    }

    protected void drawBackground(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha) {
        RenderUtil.drawHUDElement(matrices, x, y, width, height, radius, alpha);
    }

    /**
     * Draws a background with custom colors
     *
     * @param matrices The matrix stack
     * @param x X position
     * @param y Y position
     * @param width Width of the element
     * @param height Height of the element
     * @param radius Corner radius
     * @param alpha Alpha value (0-255)
     * @param c1 Top-left color
     * @param c2 Top-right color
     * @param c3 Bottom-left color
     * @param c4 Bottom-right color
     */
    protected void drawBackground(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, Color c1, Color c2, Color c3, Color c4) {
        RenderUtil.drawHUDElement(matrices, x, y, width, height, width, height, radius, 1.0f, alpha / 255.0f, 0.0f, 0.0f, c1, c2, c3, c4);
    }

    public void handleInput(double mouseX, double mouseY, int button) {
        boolean isInEditMode = (mc.currentScreen instanceof HUDScreen) ||
                (mc.currentScreen instanceof DropdownGUI dropdownGUI &&
                        dropdownGUI.getMasterContainer().getActiveTabIndex() == 1);

        if (!isInEditMode) return;
        if (isLocked()) return;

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
        boolean isInEditMode = (mc.currentScreen instanceof HUDScreen) ||
                (mc.currentScreen instanceof DropdownGUI dropdownGUI &&
                        dropdownGUI.getMasterContainer().getActiveTabIndex() == 1);

        if (!isInEditMode) return;
        if (isLocked()) return;

        if (isHovered(mouseX, mouseY)) {
            if (button == 0) {
                drag.dragging = true;
                drag.setDragPositions(new Vec2d(
                        mouseX - getPosition().x,
                        mouseY - getPosition().y
                ));
            } else if (button == 1) {
                this.toggle();
            }
        }
    }

    /**
     * Called when the element is enabled. Override this in subclasses for custom enable behavior.
     */
    protected void onEnable() {
    }

    /**
     * Called when the element is disabled. Override this in subclasses for custom disable behavior.
     */
    protected void onDisable() {
    }

    /**
     * Handles the process of enabling this element, registering any necessary events and initializing settings.
     */
    public final void superEnable() {
        Leapfrog.EVENT_BUS.register(this);

        this.settings.stream()
                .filter(value -> value instanceof dev.px.leapfrog.Setting.Impl.ModeSetting)
                .forEach(value -> ((dev.px.leapfrog.Setting.Impl.ModeSetting) value).getValue().register());

        this.settings.stream()
                .filter(value -> value instanceof BooleanSetting)
                .forEach(value -> {
                    final BooleanSetting booleanValue = (BooleanSetting) value;
                    if (booleanValue.getMode() != null && booleanValue.getValue()) {
                        booleanValue.getMode().register();
                    }
                });

        this.onEnable();
    }

    /**
     * Handles the process of disabling this element, unregistering events and cleaning up settings.
     */
    public final void superDisable() {
        try {
            Leapfrog.EVENT_BUS.unregister(this);

            this.settings.stream()
                    .filter(value -> value instanceof dev.px.leapfrog.Setting.Impl.ModeSetting)
                    .forEach(value -> ((dev.px.leapfrog.Setting.Impl.ModeSetting) value).getValue().unregister());

            this.settings.stream()
                    .filter(value -> value instanceof BooleanSetting)
                    .forEach(value -> {
                        final BooleanSetting booleanValue = (BooleanSetting) value;
                        if (booleanValue.getMode() != null) {
                            booleanValue.getMode().unregister();
                        }
                    });

            this.onDisable();
        } catch (IllegalArgumentException ignored) {

        }
    }

    @Override
    public void toggle() {
        this.setToggled(!toggled);
    }

    @Override
    public void setToggled(boolean toggled) {
        if (this.toggled == toggled) {
            return;
        }

        this.toggled = toggled;
        if (toggled) {
            superEnable();
        } else {
            superDisable();
        }
    }

    public java.util.List<Setting<?>> getAllSettings() {
        ArrayList<Setting<?>> allValues = new ArrayList<>();

        this.settings.forEach(value -> {
            List<Setting<?>> subValues = value.getSubValues();

            allValues.add(value);

            if (subValues != null) {
                allValues.addAll(subValues);
            }
        });

        return allValues;
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && drag.isDragging()) {
            drag.dragging = false;
        }
    }

    public void handleScroll(double amount) {
        boolean isInEditMode = (mc.currentScreen instanceof HUDScreen) ||
                (mc.currentScreen instanceof DropdownGUI dropdownGUI &&
                        dropdownGUI.getMasterContainer().getActiveTabIndex() == 1);

        if (isInEditMode && isHovered(mc.mouse.getX(), mc.mouse.getY())) {
            if (isLocked()) return;

            float newScale = scale + (float)(amount * SCALE_FACTOR);
            scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));
        }
    }

    public void update(double mouseX, double mouseY) {
        if (!getDrag().isDragging() || isLocked()) return;

        double newX = mouseX - getDrag().dragPositions.x;
        double newY = mouseY - getDrag().dragPositions.y;

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        newX = Math.max(0, Math.min(screenWidth - getSize().x, newX));
        newY = Math.max(0, Math.min(screenHeight - getSize().y, newY));

        setPosition(new Vec2d(newX, newY));
    }

    public boolean isHovered(double mouseX, double mouseY) {
        double effectiveWidth = size.x * scale;
        double effectiveHeight = size.y * scale;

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
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface ElementInterface {
        String name();
        String description() default "No Description...";
        double x() default 0;
        double y() default 0;
        Anchor anchor() default Anchor.NONE;
        boolean locked() default false;
        boolean background() default true;
    }
}