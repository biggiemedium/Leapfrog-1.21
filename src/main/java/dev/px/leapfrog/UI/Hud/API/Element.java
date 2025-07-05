package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;

/**
 * Refactored Element class with separated concerns
 * Now focuses on coordination between components and lifecycle management
 */
public abstract class Element extends SettingHolder implements Global {

    private final String name;
    private final String description;
    private final ElementPosition elementPosition;
    private final ElementRenderer elementRenderer;

    public Element() {
        super();
        if(!this.getClass().isAnnotationPresent(ElementInterface.class)) {
            throw new RuntimeException("No annotation in " + this.getClass().getSimpleName());
        }

        ElementInterface annotation = getInterface();
        this.name = annotation.name();
        this.description = annotation.description();

        // Initialize position component
        Vec2d defaultPos = new Vec2d(annotation.x(), annotation.y());
        Vec2d initialSize = new Vec2d(100, 20); // Default size, will be updated by subclasses
        this.elementPosition = new ElementPosition(defaultPos, initialSize, annotation.locked());

        // Initialize renderer component
        this.elementRenderer = new ElementRenderer(FontUtil.regular16);
    }

    /**
     * Abstract method that subclasses must implement for their specific rendering logic
     */
    public abstract void render(MatrixStack matrices, double mouseX, double mouseY, float delta);

    /**
     * Main rendering method called by the element manager
     */
    public final void renderInGame(MatrixStack matrices, double mouseX, double mouseY, float delta, boolean isInEditMode) {
        if (!isToggled()) return;

        matrices.push();

        if (isInEditMode) {
            elementRenderer.renderEditingBorder(
                    elementPosition.getPosition(),
                    elementPosition.getSize(),
                    elementPosition.isLocked()
            );

            // Render dummy content if the element supports it and should show dummy data
            if (this instanceof DummyRenderer && ((DummyRenderer) this).shouldRenderDummy()) {
                ((DummyRenderer) this).renderDummy(matrices, mouseX, mouseY, delta);
            } else {
                render(matrices, mouseX, mouseY, delta);
            }
        } else {
            render(matrices, mouseX, mouseY, delta);
        }

   //     render(matrices, mouseX, mouseY, delta);

        matrices.pop();
    }

    // Convenience methods for rendering (delegates to ElementRenderer)
    protected void renderText(MatrixStack matrices, String text, float x, float y, int color) {
        elementRenderer.renderText(matrices, text, x, y, color);
    }

    protected void renderTextClientColor(MatrixStack matrices, String text, float x, float y, int opacity, boolean shadow) {
        elementRenderer.renderTextWithClientColor(matrices, text, x, y, opacity, shadow);
    }

    protected float getTextWidth(String text) {
        return (float) elementRenderer.getTextDimensions(text).x;
    }

    protected float getTextHeight(String text) {
        return (float) elementRenderer.getTextDimensions(text).y;
    }

    protected void renderBackground(MatrixStack matrices, float x, float y, float width, float height) {
        BackgroundSettings settings = BackgroundManager.getElementBackgroundSettings();
        elementRenderer.renderBackground(matrices, x, y, width, height, settings);
    }

    protected void renderTextBackground(MatrixStack matrices, float x, float y, float width, float height) {
        BackgroundSettings settings = BackgroundManager.getTextBackgroundSettings();
        elementRenderer.renderBackground(matrices, x, y, width, height, settings);
    }

    // Position-related methods (delegates to ElementPosition)
    public void mouseClicked(double mouseX, double mouseY, int button, boolean isInEditMode) {
        elementPosition.handleMouseClick(mouseX, mouseY, button, isInEditMode);

        // Handle toggle on right click
        if (isInEditMode && elementPosition.isHovered(mouseX, mouseY) && button == 1) {
            this.toggle();
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        elementPosition.handleMouseRelease(mouseX, mouseY, button);
    }

    public void update(double mouseX, double mouseY) {
        elementPosition.update(mouseX, mouseY);
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return elementPosition.isHovered(mouseX, mouseY);
    }

    public void resetPosition() {
        elementPosition.resetPosition();
    }

    // Getters that delegate to components
    public Vec2d getPosition() { return elementPosition.getPosition(); }
    public void setPosition(Vec2d position) { elementPosition.setPosition(position); }

    public Vec2d getSize() { return elementPosition.getSize(); }
    protected void setSize(Vec2d size) { elementPosition.setSize(size); }

    public boolean isLocked() { return elementPosition.isLocked(); }
    public void setLocked(boolean locked) { elementPosition.setLocked(locked); }

    public boolean isDragging() { return elementPosition.isDragging(); }

    // Lifecycle methods (unchanged)
    protected void onEnable() {}
    protected void onDisable() {}

    public ElementRenderer getElementRenderer() {
        return elementRenderer;
    }

    public ElementPosition getElementPosition() {
        return elementPosition;
    }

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
        } catch (IllegalArgumentException ignored) {}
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

    public List<Setting<?>> getAllSettings() {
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

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public ElementInterface getInterface() {
        return this.getClass().getAnnotation(ElementInterface.class);
    }

    // Keep all the existing inner classes and enums unchanged
    public enum BackgroundType {
        NONE, HUD_SHADER, BLURRY, GLASS, OUTLINED
    }

    public static class BackgroundSettings {
        public boolean enabled;
        public BackgroundType type;
        public float alpha;
        public float radius;
        public float blurStrength;
        public float outlineWidth;

        public BackgroundSettings(boolean enabled, BackgroundType type, float alpha, float radius, float blurStrength, float outlineWidth) {
            this.enabled = enabled;
            this.type = type;
            this.alpha = alpha;
            this.radius = radius;
            this.blurStrength = blurStrength;
            this.outlineWidth = outlineWidth;
        }
    }

    public static class BackgroundManager {
        private static BackgroundSettings elementBackgroundSettings = new BackgroundSettings(true, BackgroundType.HUD_SHADER, 200, 2.0f, 8.0f, 1.5f);
        private static BackgroundSettings textBackgroundSettings = new BackgroundSettings(false, BackgroundType.NONE, 200, 2.0f, 8.0f, 1.5f);

        public static BackgroundSettings getElementBackgroundSettings() {
            return elementBackgroundSettings;
        }

        public static BackgroundSettings getTextBackgroundSettings() {
            return textBackgroundSettings;
        }

        public static void setElementBackgroundSettings(BackgroundSettings settings) {
            elementBackgroundSettings = settings;
        }

        public static void setTextBackgroundSettings(BackgroundSettings settings) {
            textBackgroundSettings = settings;
        }
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface ElementInterface {
        String name();
        String description() default "No Description...";
        double x() default 0;
        double y() default 0;
        boolean locked() default false;
        boolean background() default true;
    }
}