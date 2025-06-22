package dev.px.leapfrog.UI.Hud.API;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontRenderer;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;

/**
 * Handles all rendering operations for HUD elements
 * Separated from Element class to improve maintainability
 */
public class ElementRenderer {

    private final FontRenderer hudFont;

    public ElementRenderer(FontRenderer hudFont) {
        this.hudFont = hudFont;
    }

    /**
     * Renders the editing border around elements when in edit mode
     */
    public void renderEditingBorder(Vec2d position, Vec2d size, boolean isLocked) {
        float x = (float) position.x;
        float y = (float) position.y;
        float width = (float) size.x;
        float height = (float) size.y;
        float strokeWidth = 1.0f;

        Color borderColor = isLocked ? new Color(255, 80, 80, 255) : new Color(255, 255, 255, 255);
        Color fillColor = new Color(255, 255, 255, 31);

        // Draw semi-transparent background
        Leapfrog.NANOVG.drawRect(x - 2, y - 2, width + 4, height + 4, fillColor);

        // Draw border lines
        Leapfrog.NANOVG.drawLine(x - 2, y - 2, x + width + 2, y - 2, borderColor, strokeWidth);
        Leapfrog.NANOVG.drawLine(x - 2, y + height + 2, x + width + 2, y + height + 2, borderColor, strokeWidth);
        Leapfrog.NANOVG.drawLine(x - 2, y - 2, x - 2, y + height + 2, borderColor, strokeWidth);
        Leapfrog.NANOVG.drawLine(x + width + 2, y - 2, x + width + 2, y + height + 2, borderColor, strokeWidth);
    }

    /**
     * Renders background based on settings
     */
    public void renderBackground(MatrixStack matrices, float x, float y, float width, float height, Element.BackgroundSettings settings) {
        if (!settings.enabled) return;

        float alpha = settings.alpha / 255.0f;

        switch (settings.type) {
            case NONE -> {}
            case HUD_SHADER -> RenderUtil.drawHUDElement(matrices, x, y, width, height, settings.radius, alpha * 255f);
            case BLURRY -> RenderUtil.drawRoundedBlur(matrices, x, y, width, height, settings.radius, new Color(26, 26, 26), settings.blurStrength, alpha);
            case GLASS -> renderGlassBackground(x, y, width, height, settings.radius, alpha, settings.blurStrength);
            case OUTLINED -> renderOutlinedBackground(x, y, width, height, settings.radius, alpha, settings.outlineWidth);
        }
    }

    /**
     * Renders text with optional shadow
     */
    public void renderText(MatrixStack matrices, String text, float x, float y, int color) {
        hudFont.drawString(matrices, text, x, y, color);
    }

    /**
     * Renders text with client accent colors
     */
    public void renderTextWithClientColor(MatrixStack matrices, String text, float x, float y, int opacity, boolean shadow) {
        hudFont.drawStringWithClientColor(matrices, text, x, y, opacity, shadow);
    }

    /**
     * Gets text dimensions
     */
    public Vec2d getTextDimensions(String text) {
        return new Vec2d(hudFont.getStringWidth(text), hudFont.getFontHeight(text));
    }

    private void renderGlassBackground(float x, float y, float width, float height, float radius, float alpha, float blurStrength) {
        if (Leapfrog.NANOVG == null || !Leapfrog.NANOVG.isInitialized()) {
            return;
        }

        Leapfrog.NANOVG.saveState();

        try {
            long vg = Leapfrog.NANOVG.getContext();

            // Drop shadow
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x - 1, y - 1, width + 2, height + 2, radius + 1);

            Color shadowColor = new Color(0, 0, 0, (int)(alpha * 20));
            Color shadowTransparent = new Color(0, 0, 0, 0);

            NanoVGRenderer.boxGradient(vg, x - 1, y - 1, width + 2, height + 2, radius + 1, 3.0f, shadowColor, shadowTransparent);
            NanoVGRenderer.fill(vg);

            // Main glass background
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, radius);

            Color glassBase = new Color(255, 255, 255, (int)(alpha * 0.15f * 255));
            NanoVGRenderer.setFillColor(vg, glassBase);
            NanoVGRenderer.fill(vg);

            // Frosted effect with blur layers
            float maxBlurLayers = Math.min(3, (int)(blurStrength / 3));

            for (int i = 0; i < maxBlurLayers; i++) {
                float layerOffset = (i + 1) * 0.5f;
                float layerAlpha = alpha * (0.05f / (i + 1));

                NanoVGRenderer.beginPath(vg);
                NanoVGRenderer.roundedRect(vg, x - layerOffset, y - layerOffset,
                        width + layerOffset * 2, height + layerOffset * 2,
                        radius + layerOffset * 0.2f);

                Color blurInner = new Color(255, 255, 255, (int)(layerAlpha * 255));
                Color blurOuter = new Color(255, 255, 255, 0);

                NanoVGRenderer.boxGradient(vg, x, y, width, height, radius, layerOffset * 2, blurInner, blurOuter);
                NanoVGRenderer.fill(vg);
            }

            // Top highlight for glass reflection
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRectVarying(vg, x + 0.5f, y + 0.5f, width - 1, height * 0.3f,
                    Math.max(0, radius - 0.5f), Math.max(0, radius - 0.5f), 0, 0);

            Color topHighlight = new Color(255, 255, 255, (int)(alpha * 0.08f * 255));
            Color bottomHighlight = new Color(255, 255, 255, 0);

            NanoVGRenderer.linearGradient(vg, x, y, x, y + height * 0.3f, topHighlight, bottomHighlight);
            NanoVGRenderer.fill(vg);

            // Subtle border
            NanoVGRenderer.beginPath(vg);
            NanoVGRenderer.roundedRect(vg, x, y, width, height, radius);

            Color borderColor = new Color(255, 255, 255, (int)(alpha * 0.2f * 255));
            NanoVGRenderer.setStrokeColor(vg, borderColor);
            NanoVGRenderer.setStrokeWidth(vg, 0.5f);
            NanoVGRenderer.stroke(vg);

        } finally {
            Leapfrog.NANOVG.restoreState();
        }
    }

    private void renderOutlinedBackground(float x, float y, float width, float height, float radius, float alpha, float outlineWidth) {
        if (Leapfrog.NANOVG == null || !Leapfrog.NANOVG.isInitialized()) {
            return;
        }

        Leapfrog.NANOVG.saveState();

        try {
            Color outlineColor = new Color(255, 255, 255, (int)(alpha * 255));

            Leapfrog.NANOVG.drawRoundedRectOutline(
                    x, y, width, height, radius, outlineColor, outlineWidth
            );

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
}