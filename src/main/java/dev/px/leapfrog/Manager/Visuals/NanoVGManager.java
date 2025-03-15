package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;

import java.awt.Color;

/**
 * @author PX
 * @version 1.0
 * @date 2025-03-14
 */
public class NanoVGManager implements Global {

    private boolean initialized = false;


    public NanoVGManager() {
      //  this.initializeNanoVG();
    }

    /**
     * Initialize NanoVG and load default font
     */
    public void initializeNanoVG() {
        try {
            NanoVGRenderer.init();
            initialized = true;
            LOGGER.info("NanoVGManager initialized successfully.");

            int fontHandle = NanoVGRenderer.createFont("default", "assets/leapfrog/fonts/roboto.ttf");
            if (fontHandle == -1) {
                LOGGER.error("Failed to load default font!");
            }
        } catch (Exception e) {
            LOGGER.error("Failed to initialize NanoVGManager: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Begin a NanoVG rendering frame
     */
    public void beginRender() {
        if (!initialized) return;
        NanoVGRenderer.beginFrame();
    }

    /**
     * End a NanoVG rendering frame
     */
    public void endRender() {
        if (!initialized) return;
        NanoVGRenderer.endFrame();
    }

    /**
     * Clean up NanoVG resources - call during shutdown
     */
    public void shutdown() {
        if (!initialized) return;
        NanoVGRenderer.cleanup();
        initialized = false;
        LOGGER.info("NanoVGManager resources cleaned up.");
    }

    /**
     * Check if NanoVG is initialized
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Draws a rectangle
     */
    public void drawRect(float x, float y, float width, float height, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawRect(x, y, width, height, color);
    }

    /**
     * Draws a rectangle outline
     */
    public void drawRectOutline(float x, float y, float width, float height, Color color, float strokeWidth) {
        if (!initialized) return;
        NanoVGRenderer.drawRectOutline(x, y, width, height, color, strokeWidth);
    }

    /**
     * Draws a rounded rectangle
     */
    public void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawRoundedRect(x, y, width, height, radius, color);
    }

    /**
     * Draws a rounded rectangle outline
     */
    public void drawRoundedRectOutline(float x, float y, float width, float height, float radius, Color color, float strokeWidth) {
        if (!initialized) return;
        NanoVGRenderer.drawRoundedRectOutline(x, y, width, height, radius, color, strokeWidth);
    }

    /**
     * Draws a circle
     */
    public void drawCircle(float centerX, float centerY, float radius, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawCircle(centerX, centerY, radius, color);
    }

    /**
     * Draws a circle outline
     */
    public void drawCircleOutline(float centerX, float centerY, float radius, Color color, float strokeWidth) {
        if (!initialized) return;
        NanoVGRenderer.drawCircleOutline(centerX, centerY, radius, color, strokeWidth);
    }

    /**
     * Draws text
     */
    public void drawText(String text, float x, float y, String fontName, float fontSize, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawText(text, x, y, fontName, fontSize, color);
    }

    /**
     * Draws text with default font
     */
    public void drawText(String text, float x, float y, float fontSize, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawText(text, x, y, "default", fontSize, color);
    }

    /**
     * Draws centered text
     */
    public void drawCenteredText(String text, float x, float y, String fontName, float fontSize, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawCenteredText(text, x, y, fontName, fontSize, color);
    }

    /**
     * Draws centered text with default font
     */
    public void drawCenteredText(String text, float x, float y, float fontSize, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawCenteredText(text, x, y, "default", fontSize, color);
    }

    /**
     * Draws a line
     */
    public void drawLine(float x1, float y1, float x2, float y2, Color color, float strokeWidth) {
        if (!initialized) return;
        NanoVGRenderer.drawLine(x1, y1, x2, y2, color, strokeWidth);
    }

    /**
     * Creates and loads a font
     */
    public int createFont(String name, String path) {
        if (!initialized) return -1;
        return NanoVGRenderer.createFont(name, path);
    }

    /**
     * Gets the raw NanoVG context
     */
    public long getContext() {
        return NanoVGRenderer.getContext();
    }
}