package dev.px.leapfrog.Util.Render.NanoVG.Components;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.NanoVG.NanoComponent;
import dev.px.leapfrog.Util.Render.NanoVG.NanoUI;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

import java.awt.*;

/**
 * A specialized panel with glass/blur effect
 */
public class GlassPanel implements NanoComponent, Global {
    private float x;
    private float y;
    private float width;
    private float height;
    private float cornerRadius = 6f;
    private float blurAmount = 5f;
    private float borderWidth = 1.0f;
    private int transparency = 30;
    private Color backgroundColor;
    private Color borderColor = new Color(255, 255, 255, 100);
    private Color shadowColor = new Color(0, 0, 0, 50);
    private boolean dropShadow = false;
    private float shadowOffsetX = 5.0f;
    private float shadowOffsetY = 5.0f;
    private float shadowBlur = 10.0f;

    /**
     * Create a new glass panel
     * @param x X position
     * @param y Y position
     * @param width Panel width
     * @param height Panel height
     */
    public GlassPanel(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        updateBackgroundColor();
    }

    /**
     * Set background transparency
     * @param transparency Transparency value (0-100)
     * @return This panel for method chaining
     */
    public GlassPanel transparency(int transparency) {
        this.transparency = Math.max(0, Math.min(100, transparency));
        updateBackgroundColor();
        return this;
    }

    /**
     * Updates the background color based on current transparency setting
     */
    private void updateBackgroundColor() {
        int alpha = Math.min(25, (int)(transparency * 0.4f));
        this.backgroundColor = new Color(255, 255, 255, alpha);
    }

    /**
     * Set corner radius
     * @param radius Corner radius
     * @return This panel for method chaining
     */
    public GlassPanel cornerRadius(float radius) {
        this.cornerRadius = radius;
        return this;
    }

    /**
     * Set blur amount
     * @param amount Blur amount
     * @return This panel for method chaining
     */
    public GlassPanel blur(float amount) {
        this.blurAmount = amount;
        return this;
    }

    /**
     * Set border width and color
     * @param color Border color
     * @param width Border width
     * @return This panel for method chaining
     */
    public GlassPanel border(Color color, float width) {
        this.borderColor = color;
        this.borderWidth = width;
        return this;
    }

    /**
     * Set shadow color and enable/disable shadow
     * @param color Shadow color
     * @param enabled Whether shadow is enabled
     * @return This panel for method chaining
     */
    public GlassPanel shadow(Color color, boolean enabled) {
        this.shadowColor = color;
        this.dropShadow = enabled;
        return this;
    }

    /**
     * Set shadow properties
     * @param offsetX Shadow X offset
     * @param offsetY Shadow Y offset
     * @param blur Shadow blur amount
     * @return This panel for method chaining
     */
    public GlassPanel shadowProperties(float offsetX, float offsetY, float blur) {
        this.shadowOffsetX = offsetX;
        this.shadowOffsetY = offsetY;
        this.shadowBlur = blur;
        return this;
    }

    @Override
    public void render() {
        long vg = Leapfrog.NANOVG.getContext();
        if (vg == 0) return;

        NanoVGRenderer.save(vg);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            /* Render shadow if enabled */
            if (dropShadow) {
                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.roundedRect(vg, x, y, width, height, cornerRadius);
                NanoVGRenderer.boxShadow(vg, x, y, width, height, shadowBlur, shadowOffsetX, shadowOffsetY, shadowColor);
            }

            /* Apply scissoring to ensure all effects respect the rounded corners */
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, cornerRadius);
            NanoVG.nvgScissor(vg, x, y, width, height);

            /* Base frosted layer with subtle blur */
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, cornerRadius);

            /* Use a barely visible white for the base */
            NVGColor baseColor = NVGColor.mallocStack(stack);
            baseColor.r(1.0f);
            baseColor.g(1.0f);
            baseColor.b(1.0f);
            baseColor.a(transparency * 0.003f);
            NanoVG.nvgFillColor(vg, baseColor);
            NanoVG.nvgFill(vg);

            /* Create gradient overlay for depth */
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, cornerRadius);

            NVGColor topColor = NVGColor.mallocStack(stack);
            topColor.r(1.0f);
            topColor.g(1.0f);
            topColor.b(1.0f);
            topColor.a(0.05f);

            NVGColor bottomColor = NVGColor.mallocStack(stack);
            bottomColor.r(1.0f);
            bottomColor.g(1.0f);
            bottomColor.b(1.0f);
            bottomColor.a(0.01f);

            NVGPaint gradientPaint = NVGPaint.mallocStack(stack);
            NanoVG.nvgLinearGradient(vg, x, y, x, y + height, topColor, bottomColor, gradientPaint);
            NanoVG.nvgFillPaint(vg, gradientPaint);
            NanoVG.nvgFill(vg);

            /* Apply blur with smooth edge transition */
            NVGPaint blurPaint = NVGPaint.mallocStack(stack);

            NVGColor innerBlurColor = NVGColor.mallocStack(stack);
            innerBlurColor.r(1.0f);
            innerBlurColor.g(1.0f);
            innerBlurColor.b(1.0f);
            innerBlurColor.a(0.04f);

            NVGColor outerBlurColor = NVGColor.mallocStack(stack);
            outerBlurColor.r(1.0f);
            outerBlurColor.g(1.0f);
            outerBlurColor.b(1.0f);
            outerBlurColor.a(0.0f);

            /* Create a box gradient that respects the rounded corners */
            NanoVG.nvgBoxGradient(vg, x, y, width, height, cornerRadius * 0.75f,
                    blurAmount, innerBlurColor, outerBlurColor, blurPaint);

            NanoVGRenderer.beginPath(vg);
            /* Draw slightly larger than panel to create smooth edge blur */
            float blurPadding = blurAmount * 0.5f;
            NanoVG.nvgRoundedRect(vg,
                    x - blurPadding,
                    y - blurPadding,
                    width + blurPadding * 2,
                    height + blurPadding * 2,
                    cornerRadius + blurPadding);
            NanoVG.nvgFillPaint(vg, blurPaint);
            NanoVG.nvgFill(vg);

            /* Top highlight for glass reflection */
            NanoVGRenderer.beginPath(vg);
            NanoVG.nvgRoundedRect(vg, x, y, width, height * 0.4f, cornerRadius);

            NVGColor highlightTopColor = NVGColor.mallocStack(stack);
            highlightTopColor.r(1.0f);
            highlightTopColor.g(1.0f);
            highlightTopColor.b(1.0f);
            highlightTopColor.a(0.035f);

            NVGColor highlightBottomColor = NVGColor.mallocStack(stack);
            highlightBottomColor.r(1.0f);
            highlightBottomColor.g(1.0f);
            highlightBottomColor.b(1.0f);
            highlightBottomColor.a(0.0f);

            NVGPaint highlightPaint = NVGPaint.mallocStack(stack);
            NanoVG.nvgLinearGradient(vg, x, y, x, y + height * 0.4f,
                    highlightTopColor, highlightBottomColor, highlightPaint);
            NanoVG.nvgFillPaint(vg, highlightPaint);
            NanoVG.nvgFill(vg);

            /* Reset scissor */
            NanoVG.nvgResetScissor(vg);

            /* Add border for definition */
            if (borderWidth > 0) {
                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.roundedRect(vg, x, y, width, height, cornerRadius);
                NanoVGRenderer.setStrokeWidth(vg, borderWidth);
                NanoVGRenderer.setStrokeColor(vg, borderColor);
                NanoVGRenderer.stroke(vg);
            }
        }

        NanoVGRenderer.restore(vg);
    }
}