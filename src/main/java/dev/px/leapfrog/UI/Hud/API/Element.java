package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.UI.Containers.Draggable;
import dev.px.leapfrog.UI.GUI.DropdownGUI.DropdownGUI;
import dev.px.leapfrog.UI.Hud.HUDScreen;
import dev.px.leapfrog.Setting.SettingHolder;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.GameRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;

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
    private boolean locked;
    private boolean isScaling = false;
    protected FontRenderer HUDFont = FontUtil.regular16;

    private static final float SCALE_FACTOR = 0.1f;
    private static final float MIN_SCALE = 0.5f;
    private static final float MAX_SCALE = 2.0f;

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
        } else {
            throw new RuntimeException("No annotation in " + this.name);
        }
    }

    public abstract void render(MatrixStack matrices, double mouseX, double mouseY, float delta);

    /**
     * Updated renderWithScale method that accepts editing state as parameter
     */
    public void renderWithScale(MatrixStack matrices, double mouseX, double mouseY, float delta, boolean isInEditMode) {
        if (!isToggled()) return;

        matrices.push();

        if (isInEditMode) {
            drawEditingRect(matrices);
        }

        matrices.translate(position.x, position.y, 0);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-position.x, -position.y, 0);

        render(matrices, mouseX, mouseY, delta);

        matrices.pop();
    }

    /**
     * Draws the editing outline when element is in edit mode with scaling indicator
     */
    private void drawEditingRect(MatrixStack matrices) {
        float x = (float) position.x;
        float y = (float) position.y;
        float width = (float) (size.x * scale);
        float height = (float) (size.y * scale);

        int borderColor = isLocked() ? 0xFFFF5050 : (isScaling ? 0xFF00FF00 : 0xFFFFFFFF);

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

        /**
         * Show scaling indicator when element is in scaling mode
         */
        if (isScaling) {
            String scaleText = String.format("%.1fx", scale);
            float textWidth = HUDFont.getStringWidth(scaleText);
            float textHeight = HUDFont.getFontHeight(scaleText);

            float textX = x + width + 5;
            float textY = y - textHeight - 2;

            /**
             * Ensure the scale indicator stays within screen bounds
             */
            if (textX + textWidth > mc.getWindow().getScaledWidth()) {
                textX = x - textWidth - 5;
            }
            if (textY < 0) {
                textY = y + height + 2;
            }

            RenderUtil.drawRect(matrices,
                    textX - 2, textY - 1,
                    textX + textWidth + 2, textY + textHeight + 1,
                    0x80000000);

            HUDFont.drawString(matrices, scaleText, textX, textY, 0xFF00FF00);
        }
    }

    /**
     * Renders the background based on the global background settings from HUDEditor.
     * This is the main method elements should call to draw their backgrounds.
     */
    protected void renderBackground(MatrixStack matrices, float x, float y, float width, float height) {
        BackgroundSettings backgroundSettings = BackgroundManager.getElementBackgroundSettings();

        if (!backgroundSettings.enabled) return;

        BackgroundType type = backgroundSettings.type;
        float alpha = backgroundSettings.alpha / 255.0f;
        float radius = backgroundSettings.radius;

        switch (type) {
            case NONE:
                break;
            case HUD_SHADER:
                RenderUtil.drawHUDElement(matrices, x, y, width, height, radius, alpha * 255f);
                break;
            case BLURRY:
                renderBlurryGlassPanel(matrices, x, y, width, height, radius, alpha, backgroundSettings.blurStrength);
                break;
            case OUTLINED:
                renderCleanOutlinedBackground(matrices, x, y, width, height, radius, alpha, backgroundSettings.outlineWidth);
                break;
        }
    }

    /**
     * Renders the text background based on the global text background settings from HUDEditor.
     * This should be called by TextElement implementations.
     */
    protected void renderTextBackground(MatrixStack matrices, float x, float y, float width, float height) {
        BackgroundSettings backgroundSettings = BackgroundManager.getTextBackgroundSettings();

        if (!backgroundSettings.enabled) return;

        BackgroundType type = backgroundSettings.type;
        float alpha = backgroundSettings.alpha / 255.0f;
        float radius = backgroundSettings.radius;

        switch (type) {
            case NONE:
                break;
            case HUD_SHADER:
                RenderUtil.drawHUDElement(matrices, x, y, width, height, radius, alpha * 255f);
                break;
            case BLURRY:
                renderBlurryGlassPanel(matrices, x, y, width, height, radius, alpha, backgroundSettings.blurStrength);
                break;
            case OUTLINED:
                renderCleanOutlinedBackground(matrices, x, y, width, height, radius, alpha, backgroundSettings.outlineWidth);
                break;
        }
    }

    /**
     * Creates a high-quality glass panel effect using NanoVG's advanced rendering capabilities.
     * This implementation creates a proper frosted glass appearance with depth and translucency.
     */
    private void renderBlurryGlassPanel(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, float blurStrength) {
        if (Leapfrog.NANOVG == null || !Leapfrog.NANOVG.isInitialized()) {
            renderFallbackBlurry(matrices, x, y, width, height, radius, alpha, blurStrength);
            return;
        }

        Leapfrog.NANOVG.saveState();

        try {
            long vg = Leapfrog.NANOVG.getContext();

            /**
             * Create a subtle background blur shadow first for depth
             */
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x - 1, y - 1, width + 2, height + 2, radius + 1);

            Color shadowColor = new Color(0, 0, 0, (int)(alpha * 40));
            Color shadowTransparent = new Color(0, 0, 0, 0);

            NanoVGRenderer.boxGradient(vg, x, y, width, height, radius, 2.0f, shadowColor, shadowTransparent);
            NanoVGRenderer.fill(vg);

            /**
             * Main glass background - subtle and translucent to allow text readability
             */
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, radius);

            Color glassBase = new Color(20, 20, 30, (int)(alpha * 85));
            NanoVGRenderer.setFillColor(vg, glassBase);
            NanoVGRenderer.fill(vg);

            /**
             * Create the frosted glass blur effect using multiple box gradients
             * This simulates the light scattering that happens in real frosted glass
             */
            float blurDistance = Math.min(blurStrength * 0.6f, 8.0f);

            for (int i = 0; i < 3; i++) {
                float layerOffset = (i + 1) * (blurDistance / 3.0f);
                float layerAlpha = alpha * (0.15f / (i + 1));

                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.roundedRect(vg, x - layerOffset, y - layerOffset,
                        width + layerOffset * 2, height + layerOffset * 2,
                        radius + layerOffset * 0.3f);

                Color blurInner = new Color(60, 60, 80, (int)(layerAlpha * 255));
                Color blurOuter = new Color(60, 60, 80, 0);

                NanoVGRenderer.boxGradient(vg, x, y, width, height, radius, layerOffset, blurInner, blurOuter);
                NanoVGRenderer.fill(vg);
            }

            /**
             * Add the signature glass highlight at the top for authenticity
             */
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRectVarying(vg, x + 0.5f, y + 0.5f, width - 1, height * 0.4f,
                    Math.max(0, radius - 0.5f), Math.max(0, radius - 0.5f), 0, 0);

            Color topHighlight = new Color(255, 255, 255, (int)(alpha * 12));
            Color bottomHighlight = new Color(255, 255, 255, 0);

            NanoVGRenderer.linearGradient(vg, x, y, x, y + height * 0.4f, topHighlight, bottomHighlight);
            NanoVGRenderer.fill(vg);

            /**
             * Add a very subtle border to define the glass edge
             */
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, radius);

            Color borderColor = new Color(255, 255, 255, (int)(alpha * 25));
            NanoVGRenderer.setStrokeColor(vg, borderColor);
            NanoVGRenderer.setStrokeWidth(vg, 0.3f);
            NanoVGRenderer.stroke(vg);

        } finally {
            Leapfrog.NANOVG.restoreState();
        }
    }

    /**
     * Creates a clean, modern outlined background using NanoVG for smooth rendering.
     * Features perfectly smooth rounded corners and consistent line thickness.
     */
    private void renderCleanOutlinedBackground(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, float outlineWidth) {
        if (Leapfrog.NANOVG == null || !Leapfrog.NANOVG.isInitialized()) {
            renderFallbackOutlined(matrices, x, y, width, height, radius, alpha, outlineWidth);
            return;
        }

        Leapfrog.NANOVG.saveState();

        try {
            Color outlineColor = new Color(255, 255, 255, (int)(alpha * 255));

            /**
             * Use NanoVG's superior outline rendering for pixel-perfect results
             */
            Leapfrog.NANOVG.drawRoundedRectOutline(
                    x, y, width, height, radius, outlineColor, outlineWidth
            );

            /**
             * Add a subtle inner shadow for depth without background fill
             */
            if (outlineWidth > 1.0f) {
                Color innerShadow = new Color(0, 0, 0, (int)(alpha * 30));
                float inset = outlineWidth * 0.5f;

                Leapfrog.NANOVG.drawRoundedRectOutline(
                        x + inset, y + inset,
                        width - inset * 2, height - inset * 2,
                        Math.max(0, radius - inset),
                        innerShadow, outlineWidth * 0.3f
                );
            }

        } finally {
            Leapfrog.NANOVG.restoreState();
        }
    }

    /**
     * Fallback blur rendering when NanoVG is unavailable.
     * Uses standard Minecraft rendering with layered effects.
     */
    private void renderFallbackBlurry(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, float blurStrength) {
        float blurLayers = Math.min(blurStrength, 8.0f);

        for (int i = 0; i < blurLayers; i++) {
            float layerAlpha = (alpha * 0.6f) / blurLayers;
            float offset = i * 0.4f;

            Color layerColor = new Color(25, 25, 35, Math.max(1, (int)(layerAlpha * 255)));

            RenderUtil.drawHUDElement(matrices,
                    x - offset, y - offset,
                    width + (offset * 2), height + (offset * 2),
                    radius + (offset * 0.3f),
                    layerColor.getAlpha()
            );
        }

        /**
         * Add highlight effect
         */
        Color highlight = new Color(255, 255, 255, (int)(alpha * 15));
        RenderUtil.drawHUDElement(matrices, x, y, width, height * 0.2f, radius, highlight.getAlpha());
    }

    /**
     * Fallback outlined rendering when NanoVG is unavailable.
     * Uses line drawing for acceptable quality.
     */
    private void renderFallbackOutlined(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, float outlineWidth) {
        Color outlineColor = new Color(255, 255, 255, (int)(alpha * 255));
        int argb = outlineColor.getRGB();

        /**
         * Draw outline using line segments for rounded rectangle
         */
        if (radius > 0) {
            /**
             * For rounded rectangles, approximate with line segments
             */
            int segments = Math.max(4, Math.min(12, (int)(radius)));
            float angleStep = (float)(Math.PI / 2) / segments;

            /**
             * Draw the four sides and corners
             */
            RenderUtil.drawLine(matrices, x + radius, y, x + width - radius, y, outlineWidth, argb);
            RenderUtil.drawLine(matrices, x + width, y + radius, x + width, y + height - radius, outlineWidth, argb);
            RenderUtil.drawLine(matrices, x + width - radius, y + height, x + radius, y + height, outlineWidth, argb);
            RenderUtil.drawLine(matrices, x, y + height - radius, x, y + radius, outlineWidth, argb);

            /**
             * Draw corner arcs (simplified)
             */
            for (int corner = 0; corner < 4; corner++) {
                float cornerX = (corner % 2 == 0) ? x + radius : x + width - radius;
                float cornerY = (corner < 2) ? y + radius : y + height - radius;

                for (int i = 0; i < segments; i++) {
                    float angle1 = corner * (float)(Math.PI / 2) + i * angleStep;
                    float angle2 = corner * (float)(Math.PI / 2) + (i + 1) * angleStep;

                    float x1 = cornerX + (float)Math.cos(angle1) * radius;
                    float y1 = cornerY + (float)Math.sin(angle1) * radius;
                    float x2 = cornerX + (float)Math.cos(angle2) * radius;
                    float y2 = cornerY + (float)Math.sin(angle2) * radius;

                    RenderUtil.drawLine(matrices, x1, y1, x2, y2, outlineWidth, argb);
                }
            }
        } else {
            /**
             * Simple rectangle outline
             */
            RenderUtil.drawLine(matrices, x, y, x + width, y, outlineWidth, argb);
            RenderUtil.drawLine(matrices, x + width, y, x + width, y + height, outlineWidth, argb);
            RenderUtil.drawLine(matrices, x + width, y + height, x, y + height, outlineWidth, argb);
            RenderUtil.drawLine(matrices, x, y + height, x, y, outlineWidth, argb);
        }
    }

    /**
     * @deprecated Use renderBackground instead
     */
    @Deprecated
    protected void drawBackground(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha) {
        RenderUtil.drawHUDElement(matrices, x, y, width, height, radius, alpha);
    }

    /**
     * @deprecated Use renderBackground instead
     */
    @Deprecated
    protected void drawBackground(MatrixStack matrices, float x, float y, float width, float height, float radius, float alpha, Color c1, Color c2, Color c3, Color c4) {
        RenderUtil.drawHUDElement(matrices, x, y, width, height, width, height, radius, 1.0f, alpha / 255.0f, 0.0f, 0.0f, c1, c2, c3, c4);
    }

    /**
     * Updated mouse click handler that accepts editing state as parameter with middle mouse button support
     */
    public void mouseClicked(double mouseX, double mouseY, int button, boolean isInEditMode) {
        if (!isInEditMode) return;
        if (isLocked()) return;

        if (isHovered(mouseX, mouseY)) {
            if (button == 0) {
                drag.dragging = true;
                drag.setDragPositions(new Vec2d(
                        mouseX - getPosition().x,
                        mouseY - getPosition().y
                ));
                isScaling = false;
            } else if (button == 1) {
                this.toggle();
            } else if (button == 2) {
                /**
                 * Middle mouse button activates scaling mode
                 */
                isScaling = true;
                drag.dragging = false;
            }
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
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
        } else if (button == 2) {
            /**
             * Release middle mouse button to exit scaling mode
             */
            isScaling = false;
        }
    }

    /**
     * Updated scroll handler that accepts editing state and checks for scaling mode
     */
    public void handleScroll(double amount, boolean isInEditMode) {
        if (isInEditMode && isHovered(mc.mouse.getX(), mc.mouse.getY())) {
            if (isLocked()) return;

            /**
             * Only scale when in scaling mode (middle mouse button pressed) or with normal scroll
             */
            if (isScaling || !isScaling) {
                float newScale = scale + (float)(amount * SCALE_FACTOR);
                scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));
            }
        }
    }

    /**
     * Special scaling method for middle mouse button + scroll wheel combination
     */
    public void handleScalingScroll(double amount, boolean isInEditMode) {
        if (isInEditMode && isScaling && isHovered(mc.mouse.getX(), mc.mouse.getY())) {
            if (isLocked()) return;

            /**
             * Use a more precise scaling factor when in dedicated scaling mode
             */
            float preciseScaleFactor = SCALE_FACTOR * 0.5f;
            float newScale = scale + (float)(amount * preciseScaleFactor);
            scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));
        }
    }

    public void update(double mouseX, double mouseY) {
        if (!getDrag().isDragging() || isLocked() || isScaling) return;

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

    public boolean isScaling() {
        return isScaling;
    }

    public void setScaling(boolean scaling) {
        this.isScaling = scaling;
    }

    /**
     * Background type enumeration for cleaner type checking
     */
    public enum BackgroundType {
        NONE, HUD_SHADER, BLURRY, OUTLINED
    }

    /**
     * Data structure to hold background settings
     */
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

    /**
     * Global background manager that provides settings to all elements
     */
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
        Anchor anchor() default Anchor.NONE;
        boolean locked() default false;
        boolean background() default true;
    }
}