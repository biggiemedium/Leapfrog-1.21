package dev.px.leapfrog.Util.Render.NanoVG;

import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.nanovg.*;
import org.lwjgl.system.MemoryStack;

import java.awt.Color;
import java.nio.FloatBuffer;

/**
 * NanoVGRenderer - Simple immediate mode renderer using NanoVG
 * @author PX
 * @version 1.0
 * @date 2025-02-27
 */
public class NanoVGRenderer {

    private static long nvgContext;
    private static float ratio;

    /**
     * Initializes the NanoVG context
     * Should be called once during mod initialization
     */
    public static void init() {
        nvgContext = NanoVGGL3.nnvgCreate(NanoVGGL3.NVG_ANTIALIAS | NanoVGGL3.NVG_STENCIL_STROKES);
        if (nvgContext == 0) {
            Leapfrog.LOGGER.error("Could not initialize NanoVG!");
        } else {
            Leapfrog.LOGGER.info("NanoVG initialized successfully!");
        }
    }

    /**
     * Begins a new NanoVG drawing frame
     * Call this before any drawing operations
     */
    public static void beginFrame() {
        if (nvgContext == 0) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        int windowWidth = mc.getWindow().getFramebufferWidth();
        int windowHeight = mc.getWindow().getFramebufferHeight();
        ratio = (float) windowWidth / (float) mc.getWindow().getScaledWidth();

        NanoVG.nvgBeginFrame(nvgContext, windowWidth, windowHeight, ratio);
    }

    /**
     * Ends the current NanoVG drawing frame
     * Call this after all drawing operations are complete
     */
    public static void endFrame() {
        if (nvgContext == 0) return;
        NanoVG.nvgEndFrame(nvgContext);
    }

    /**
     * Cleans up NanoVG resources
     * Should be called when the mod is being shut down
     */
    public static void cleanup() {
        if (nvgContext != 0) {
            NanoVGGL3.nvgDelete(nvgContext);
            nvgContext = 0;
        }
    }

    /**
     * Draws a filled rectangle
     */
    public static void drawRect(float x, float y, float width, float height, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f)
                    .g(color.getGreen() / 255f)
                    .b(color.getBlue() / 255f)
                    .a(color.getAlpha() / 255f);

            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgRect(nvgContext, x, y, width, height);
            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgFill(nvgContext);
        }
    }

    /**
     * Draws a rectangle outline
     */
    public static void drawRectOutline(float x, float y, float width, float height, float strokeWidth, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f)
                    .g(color.getGreen() / 255f)
                    .b(color.getBlue() / 255f)
                    .a(color.getAlpha() / 255f);

            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgRect(nvgContext, x, y, width, height);
            NanoVG.nvgStrokeColor(nvgContext, nvgColor);
            NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
            NanoVG.nvgStroke(nvgContext);
        }
    }

    /**
     * Draws a rounded rectangle
     */
    public static void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f)
                    .g(color.getGreen() / 255f)
                    .b(color.getBlue() / 255f)
                    .a(color.getAlpha() / 255f);

            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgRoundedRect(nvgContext, x, y, width, height, radius);
            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgFill(nvgContext);
        }
    }

    /**
     * Draws a rounded rectangle outline
     */
    public static void drawRoundedRectOutline(float x, float y, float width, float height, float radius, float strokeWidth, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f)
                    .g(color.getGreen() / 255f)
                    .b(color.getBlue() / 255f)
                    .a(color.getAlpha() / 255f);

            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgRoundedRect(nvgContext, x, y, width, height, radius);
            NanoVG.nvgStrokeColor(nvgContext, nvgColor);
            NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
            NanoVG.nvgStroke(nvgContext);
        }
    }

    /**
     * Draws a circle
     */
    public static void drawCircle(float x, float y, float radius, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f)
                    .g(color.getGreen() / 255f)
                    .b(color.getBlue() / 255f)
                    .a(color.getAlpha() / 255f);

            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgCircle(nvgContext, x, y, radius);
            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgFill(nvgContext);
        }
    }

    /**
     * Draws a circle outline
     */
    public static void drawCircleOutline(float x, float y, float radius, float strokeWidth, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f)
                    .g(color.getGreen() / 255f)
                    .b(color.getBlue() / 255f)
                    .a(color.getAlpha() / 255f);

            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgCircle(nvgContext, x, y, radius);
            NanoVG.nvgStrokeColor(nvgContext, nvgColor);
            NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
            NanoVG.nvgStroke(nvgContext);
        }
    }

    /**
     * Draws a line between two points
     */
    public static void drawLine(float x1, float y1, float x2, float y2, float strokeWidth, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f)
                    .g(color.getGreen() / 255f)
                    .b(color.getBlue() / 255f)
                    .a(color.getAlpha() / 255f);

            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgMoveTo(nvgContext, x1, y1);
            NanoVG.nvgLineTo(nvgContext, x2, y2);
            NanoVG.nvgStrokeColor(nvgContext, nvgColor);
            NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
            NanoVG.nvgStroke(nvgContext);
        }
    }

    /**
     * Loads and returns a font handle
     * @param name Name to identify the font
     * @param path Path to the font file
     * @return Font handle or -1 if loading failed
     */
    public static int createFont(String name, String path) {
        if (nvgContext == 0) return -1;
        return NanoVG.nvgCreateFont(nvgContext, name, path);
    }

    /**
     * Sets the current font by name
     * @param name Font name previously loaded with createFont
     */
    public static void setFont(String name) {
        if (nvgContext == 0) return;
        NanoVG.nvgFontFace(nvgContext, name);
    }

    /**
     * Sets the text size
     * @param size Text size in pixels
     */
    public static void setFontSize(float size) {
        if (nvgContext == 0) return;
        NanoVG.nvgFontSize(nvgContext, size);
    }

    /**
     * Sets text alignment
     * @param alignment Text alignment, use NanoVG constants:
     *                  NVG_ALIGN_LEFT, NVG_ALIGN_CENTER, NVG_ALIGN_RIGHT, etc.
     */
    public static void setTextAlign(int alignment) {
        if (nvgContext == 0) return;
        NanoVG.nvgTextAlign(nvgContext, alignment);
    }

    /**
     * Draws text at the specified position
     */
    public static void drawText(String text, float x, float y, Color color) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor nvgColor = NVGColor.calloc(stack);
            nvgColor.r(color.getRed() / 255f)
                    .g(color.getGreen() / 255f)
                    .b(color.getBlue() / 255f)
                    .a(color.getAlpha() / 255f);

            NanoVG.nvgFillColor(nvgContext, nvgColor);
            NanoVG.nvgText(nvgContext, x, y, text);
        }
    }

    /**
     * Measures text width given current font settings
     * @param text Text to measure
     * @return Width of the text in pixels
     */
    public static float measureTextWidth(String text) {
        if (nvgContext == 0) return 0;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer bounds = stack.mallocFloat(4);
            return NanoVG.nvgTextBounds(nvgContext, 0, 0, text, bounds);
        }
    }

    /**
     * Creates a linear gradient
     */
    public static void linearGradient(float sx, float sy, float ex, float ey, Color startColor, Color endColor) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            NVGColor start = NVGColor.calloc(stack);
            start.r(startColor.getRed() / 255f)
                    .g(startColor.getGreen() / 255f)
                    .b(startColor.getBlue() / 255f)
                    .a(startColor.getAlpha() / 255f);

            NVGColor end = NVGColor.calloc(stack);
            end.r(endColor.getRed() / 255f)
                    .g(endColor.getGreen() / 255f)
                    .b(endColor.getBlue() / 255f)
                    .a(endColor.getAlpha() / 255f);

            NVGPaint paint = NVGPaint.malloc(stack);
            NanoVG.nvgLinearGradient(nvgContext, sx, sy, ex, ey, start, end, paint);
            NanoVG.nvgFillPaint(nvgContext, paint);
        }
    }

     /**
     * Draws a blurry rounded rectangle with glass effect
     * @param x X coordinate
     * @param y Y coordinate
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     * @param blurSize Size of the blur effect (0-20)
     * @param backgroundColor Base color of the rectangle
     * @param opacity Opacity of the glass effect (0.0-1.0)
     */
    public static void drawBlurryRoundedRect(float x, float y, float width, float height, float radius, float blurSize, Color backgroundColor, float opacity) {
        if (nvgContext == 0) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            // Save current state
            NanoVG.nvgSave(nvgContext);

            // Shadow colors
            NVGColor shadowColor = NVGColor.calloc(stack);
            shadowColor.r(0).g(0).b(0).a(0.5f);

            NVGColor transparent = NVGColor.calloc(stack);
            transparent.r(0).g(0).b(0).a(0);

            // Create a box gradient for shadow
            NVGPaint shadowPaint = NVGPaint.malloc(stack);
            NanoVG.nvgBoxGradient(nvgContext,
                    x - blurSize, y - blurSize,
                    width + blurSize * 2, height + blurSize * 2,
                    radius, blurSize,
                    shadowColor, transparent, shadowPaint);

            // Draw shadow
            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgRect(nvgContext, x - blurSize * 2, y - blurSize * 2, width + blurSize * 4, height + blurSize * 4);
            NanoVG.nvgRoundedRect(nvgContext, x, y, width, height, radius);
            NanoVG.nvgPathWinding(nvgContext, NanoVG.NVG_HOLE);
            NanoVG.nvgFillPaint(nvgContext, shadowPaint);
            NanoVG.nvgFill(nvgContext);

            // Draw the glass rectangle
            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgRoundedRect(nvgContext, x, y, width, height, radius);

            // Fill with base color
            NVGColor baseColor = NVGColor.calloc(stack);
            baseColor.r(backgroundColor.getRed() / 255f)
                    .g(backgroundColor.getGreen() / 255f)
                    .b(backgroundColor.getBlue() / 255f)
                    .a(opacity);

            NanoVG.nvgFillColor(nvgContext, baseColor);
            NanoVG.nvgFill(nvgContext);

            // Add highlight for glass effect
            NanoVG.nvgBeginPath(nvgContext);
            NanoVG.nvgRoundedRect(nvgContext, x, y, width, height/2, radius);

            // Create gradient for glass highlight
            NVGColor highlight = NVGColor.calloc(stack);
            highlight.r(1.0f).g(1.0f).b(1.0f).a(0.2f);

            NVGPaint gradPaint = NVGPaint.malloc(stack);
            NanoVG.nvgLinearGradient(nvgContext,
                    x, y,
                    x, y + height/2,
                    highlight, transparent, gradPaint);

            NanoVG.nvgFillPaint(nvgContext, gradPaint);
            NanoVG.nvgFill(nvgContext);

            // Restore state
            NanoVG.nvgRestore(nvgContext);
        }
    }

    /**
     * Fills current path with a gradient or pattern
     */
    public static void fillPaint(NVGPaint paint) {
        if (nvgContext == 0) return;
        NanoVG.nvgFillPaint(nvgContext, paint);
        NanoVG.nvgFill(nvgContext);
    }

    /**
     * Strokes current path with a gradient or pattern
     */
    public static void strokePaint(NVGPaint paint, float strokeWidth) {
        if (nvgContext == 0) return;
        NanoVG.nvgStrokeWidth(nvgContext, strokeWidth);
        NanoVG.nvgStrokePaint(nvgContext, paint);
        NanoVG.nvgStroke(nvgContext);
    }
}