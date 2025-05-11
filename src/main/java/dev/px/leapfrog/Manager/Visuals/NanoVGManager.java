package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Font.FontDebugger;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;

import java.awt.Color;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/**
 * High-level manager for NanoVG rendering
 * Provides simplified API for common rendering tasks
 *
 * @author PX
 * @version 1.0
 * @date 2025-03-14
 */
public class NanoVGManager implements Global {

    private boolean initialized = false;
    private final Map<String, Integer> loadedFonts = new HashMap<>();

    /**
     * Creates and initializes the NanoVG manager
     */
    public NanoVGManager() {
        this.initializeNanoVG();
    }

    /**
     * Initialize NanoVG and load default font
     */
    public void initializeNanoVG() {
        try {
            NanoVGRenderer.init();
            initialized = true;
            LOGGER.info("NanoVGManager initialized successfully.");

            loadDefaultFont();
            loadAdditionalFonts();

        } catch (Exception e) {
            LOGGER.error("Failed to initialize NanoVGManager: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Load the default font with fallback mechanisms
     */
    private void loadDefaultFont() {
        long vg = NanoVGRenderer.getContext();
        int fontHandle = -1;

        try {
            fontHandle = loadFontWithMultiplePaths(vg, "default", "assets/leapfrog/fonts/regular.ttf");
        } catch (Exception e) {
            LOGGER.error("Error during standard font loading: " + e.getMessage());
        }

        if (fontHandle == -1) {
            LOGGER.error("Failed to load font through standard paths, trying embedded font...");
            fontHandle = FontDebugger.loadFallbackFont(vg);

            if (fontHandle != -1) {
                LOGGER.info("Loaded fallback embedded font successfully");
                loadedFonts.put("default", fontHandle);
            } else {
                LOGGER.error("Failed to load any font - text rendering will not work");
            }
        } else {
            LOGGER.info("Default font loaded successfully");
            loadedFonts.put("default", fontHandle);
        }
    }

    /**
     * Load additional fonts for use in the application
     */
    private void loadAdditionalFonts() {
        loadFontWithEmbeddedFallback("regular", "assets/leapfrog/fonts/regular.ttf");
        loadFontWithEmbeddedFallback("regular_bold", "assets/leapfrog/fonts/regular_bold.ttf");

        LOGGER.info("Loaded " + loadedFonts.size() + " fonts successfully");
    }

    /**
     * Load a font with an embedded fallback option
     */
    private boolean loadFontWithEmbeddedFallback(String name, String path) {
        long vg = NanoVGRenderer.getContext();

        int fontHandle = loadFontWithMultiplePaths(vg, name, path);

        if (fontHandle != -1) {
            loadedFonts.put(name, fontHandle);
            LOGGER.info("Font '" + name + "' loaded successfully");
            return true;
        }

        // Try embedded fallback
        fontHandle = FontDebugger.loadFallbackFont(vg, name);
        if (fontHandle != -1) {
            loadedFonts.put(name, fontHandle);
            LOGGER.info("Font '" + name + "' loaded via embedded fallback");
            return true;
        }

        LOGGER.warn("Could not load font: " + name);
        return false;
    }

    /**
     * Try loading a font using multiple path strategies
     */
    private int loadFontWithMultiplePaths(long vg, String name, String primaryPath) {
        // First, try loading directly
        int fontHandle = NanoVGRenderer.createFont(name, primaryPath);
        if (fontHandle != -1) return fontHandle;

        // Try extracting from classpath
        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream(primaryPath);
            if (is != null) {
                Path tempFile = Files.createTempFile("nanovg_font_" + name, ".ttf");
                Files.copy(is, tempFile, StandardCopyOption.REPLACE_EXISTING);
                is.close();

                fontHandle = NanoVGRenderer.createFont(name, tempFile.toString());

                try {
                    Files.deleteIfExists(tempFile);
                } catch (Exception e) {
                    // Ignore cleanup errors
                }

                if (fontHandle != -1) return fontHandle;
            }
        } catch (Exception e) {
            LOGGER.debug("Failed to extract font from classpath: " + e.getMessage());
        }

        // Try standard alternative paths
        String[] alternatives = {
                "leapfrog/fonts/" + name + ".ttf",
                "/assets/leapfrog/fonts/" + name + ".ttf",
                "fonts/" + name + ".ttf",
                "assets/minecraft/fonts/" + name + ".ttf"
        };

        for (String path : alternatives) {
            fontHandle = NanoVGRenderer.createFont(name, path);
            if (fontHandle != -1) return fontHandle;

            // Try extracting from classpath
            try {
                InputStream is = getClass().getClassLoader().getResourceAsStream(path);
                if (is != null) {
                    Path tempFile = Files.createTempFile("nanovg_font_" + name, ".ttf");
                    Files.copy(is, tempFile, StandardCopyOption.REPLACE_EXISTING);
                    is.close();

                    fontHandle = NanoVGRenderer.createFont(name, tempFile.toString());

                    try {
                        Files.deleteIfExists(tempFile);
                    } catch (Exception e) {
                        // Ignore cleanup errors
                    }

                    if (fontHandle != -1) return fontHandle;
                }
            } catch (Exception e) {
                LOGGER.debug("Failed to extract font from classpath: " + e.getMessage());
            }
        }

        return -1;
    }

    /**
     * Load a custom font from specified path
     * @param name Font name for reference
     * @param path Path to font file
     * @return True if font loaded successfully
     */
    public boolean loadFont(String name, String path) {
        if (!initialized) return false;

        int fontHandle = loadFontWithMultiplePaths(NanoVGRenderer.getContext(), name, path);
        if (fontHandle != -1) {
            loadedFonts.put(name, fontHandle);
            LOGGER.info("Custom font '" + name + "' loaded successfully");
            return true;
        }

        LOGGER.error("Failed to load custom font: " + name);
        return false;
    }

    /**
     * Check if a font is loaded by name
     * @param fontName Font name
     * @return True if font exists
     */
    public boolean isFontLoaded(String fontName) {
        return loadedFonts.containsKey(fontName);
    }

    /**
     * Get all loaded font names
     * @return Array of font names
     */
    public String[] getLoadedFontNames() {
        return loadedFonts.keySet().toArray(new String[0]);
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
     * @return True if initialized, false otherwise
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Draws a rectangle
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param color Fill color
     */
    public void drawRect(float x, float y, float width, float height, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawRect(x, y, width, height, color);
    }

    /**
     * Draws a rectangle outline
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param color Stroke color
     * @param strokeWidth Stroke width
     */
    public void drawRectOutline(float x, float y, float width, float height, Color color, float strokeWidth) {
        if (!initialized) return;
        NanoVGRenderer.drawRectOutline(x, y, width, height, color, strokeWidth);
    }

    /**
     * Draws a rounded rectangle
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     * @param color Fill color
     */
    public void drawRoundedRect(float x, float y, float width, float height, float radius, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawRoundedRect(x, y, width, height, radius, color);
    }

    /**
     * Draws a rounded rectangle outline
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     * @param color Stroke color
     * @param strokeWidth Stroke width
     */
    public void drawRoundedRectOutline(float x, float y, float width, float height, float radius, Color color, float strokeWidth) {
        if (!initialized) return;
        NanoVGRenderer.drawRoundedRectOutline(x, y, width, height, radius, color, strokeWidth);
    }

    /**
     * Draws a circle
     * @param centerX Center X position
     * @param centerY Center Y position
     * @param radius Circle radius
     * @param color Fill color
     */
    public void drawCircle(float centerX, float centerY, float radius, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawCircle(centerX, centerY, radius, color);
    }

    /**
     * Draws a circle outline
     * @param centerX Center X position
     * @param centerY Center Y position
     * @param radius Circle radius
     * @param color Stroke color
     * @param strokeWidth Stroke width
     */
    public void drawCircleOutline(float centerX, float centerY, float radius, Color color, float strokeWidth) {
        if (!initialized) return;
        NanoVGRenderer.drawCircleOutline(centerX, centerY, radius, color, strokeWidth);
    }

    /**
     * Draws text
     * @param text Text content
     * @param x X position
     * @param y Y position
     * @param fontName Font name
     * @param fontSize Font size
     * @param color Text color
     */
    public void drawText(String text, float x, float y, String fontName, float fontSize, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawText(text, x, y, fontName, fontSize, color);
    }

    /**
     * Draws text with default font
     * @param text Text content
     * @param x X position
     * @param y Y position
     * @param fontSize Font size
     * @param color Text color
     */
    public void drawText(String text, float x, float y, float fontSize, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawText(text, x, y, "default", fontSize, color);
    }

    /**
     * Draws centered text
     * @param text Text content
     * @param x Center X position
     * @param y Center Y position
     * @param fontName Font name
     * @param fontSize Font size
     * @param color Text color
     */
    public void drawCenteredText(String text, float x, float y, String fontName, float fontSize, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawCenteredText(text, x, y, fontName, fontSize, color);
    }

    /**
     * Draws centered text with default font
     * @param text Text content
     * @param x Center X position
     * @param y Center Y position
     * @param fontSize Font size
     * @param color Text color
     */
    public void drawCenteredText(String text, float x, float y, float fontSize, Color color) {
        if (!initialized) return;
        NanoVGRenderer.drawCenteredText(text, x, y, "default", fontSize, color);
    }

    /**
     * Draws a line
     * @param x1 Start X position
     * @param y1 Start Y position
     * @param x2 End X position
     * @param y2 End Y position
     * @param color Line color
     * @param strokeWidth Line width
     */
    public void drawLine(float x1, float y1, float x2, float y2, Color color, float strokeWidth) {
        if (!initialized) return;
        NanoVGRenderer.drawLine(x1, y1, x2, y2, color, strokeWidth);
    }

    /**
     * Draws a blurry rectangle
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     * @param color Fill color
     * @param blurAmount Blur amount
     */
    public void drawBlurryRect(float x, float y, float width, float height, float radius, Color color, float blurAmount) {
        if (!initialized) return;
        NanoVGRenderer.drawBlurryRect(x, y, width, height, radius, color, blurAmount);
    }

    /**
     * Draw a glass panel effect
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param radius Corner radius
     * @param backgroundColor Background color
     * @param borderColor Border color
     * @param borderWidth Border width
     * @param blurAmount Blur amount
     */
    public void drawGlassPanel(float x, float y, float width, float height, float radius,
                               Color backgroundColor, Color borderColor, float borderWidth, float blurAmount) {
        if (!initialized) return;
        NanoVGRenderer.drawGlassPanel(x, y, width, height, radius, backgroundColor, borderColor, borderWidth, blurAmount);
    }

    /**
     * Draw a shadow behind a shape
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param blur Blur amount
     * @param offsetX X offset
     * @param offsetY Y offset
     * @param color Shadow color
     */
    public void drawShadow(float x, float y, float width, float height, float blur, float offsetX, float offsetY, Color color) {
        if (!initialized) return;
        long vg = NanoVGRenderer.getContext();
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.rect(vg, x, y, width, height);
        NanoVGRenderer.boxShadow(vg, x, y, width, height, blur, offsetX, offsetY, color);
    }

    /**
     * Draw text with a shadow
     * @param text Text content
     * @param x X position
     * @param y Y position
     * @param fontSize Font size
     * @param textColor Text color
     * @param shadowColor Shadow color
     * @param shadowOffset Shadow offset
     */
    public void drawTextWithShadow(String text, float x, float y, float fontSize, Color textColor, Color shadowColor, float shadowOffset) {
        if (!initialized) return;
        drawText(text, x + shadowOffset, y + shadowOffset, fontSize, shadowColor);
        drawText(text, x, y, fontSize, textColor);
    }

    /**
     * Draw text with a glow effect
     * @param text Text content
     * @param x X position
     * @param y Y position
     * @param fontSize Font size
     * @param textColor Text color
     * @param glowColor Glow color
     * @param glowSize Glow size
     */
    public void drawTextWithGlow(String text, float x, float y, float fontSize, Color textColor, Color glowColor, float glowSize) {
        if (!initialized) return;

        long vg = NanoVGRenderer.getContext();

        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, fontSize);

        for (float i = glowSize; i > 0; i -= 0.5f) {
            Color currentGlow = new Color(
                    glowColor.getRed(),
                    glowColor.getGreen(),
                    glowColor.getBlue(),
                    (int)(glowColor.getAlpha() * (i / glowSize) / 2)
            );
            drawText(text, x, y, fontSize, currentGlow);
        }

        drawText(text, x, y, fontSize, textColor);
    }

    /**
     * Draw a horizontal gradient rectangle
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param startColor Start color
     * @param endColor End color
     */
    public void drawGradientRect(float x, float y, float width, float height, Color startColor, Color endColor) {
        if (!initialized) return;

        long vg = NanoVGRenderer.getContext();
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.rect(vg, x, y, width, height);
        NanoVGRenderer.linearGradient(vg, x, y, x + width, y, startColor, endColor);
        NanoVGRenderer.fill(vg);
    }

    /**
     * Draw a vertical gradient rectangle
     * @param x X position
     * @param y Y position
     * @param width Width
     * @param height Height
     * @param topColor Top color
     * @param bottomColor Bottom color
     */
    public void drawVerticalGradientRect(float x, float y, float width, float height, Color topColor, Color bottomColor) {
        if (!initialized) return;

        long vg = NanoVGRenderer.getContext();
        NanoVGRenderer.beginPath(vg);
        NanoVGRenderer.rect(vg, x, y, width, height);
        NanoVGRenderer.linearGradient(vg, x, y, x, y + height, topColor, bottomColor);
        NanoVGRenderer.fill(vg);
    }

    /**
     * Creates and loads a font
     * @param name Font name
     * @param path Font file path
     * @return Font handle or -1 if failed
     */
    public int createFont(String name, String path) {
        if (!initialized) return -1;
        return NanoVGRenderer.createFont(name, path);
    }

    /**
     * Gets the raw NanoVG context
     * @return NanoVG context pointer
     */
    public long getContext() {
        return NanoVGRenderer.getContext();
    }

    /**
     * Save current rendering state
     */
    public void saveState() {
        if (!initialized) return;
        NanoVGRenderer.save(NanoVGRenderer.getContext());
    }

    /**
     * Restore previously saved rendering state
     */
    public void restoreState() {
        if (!initialized) return;
        NanoVGRenderer.restore(NanoVGRenderer.getContext());
    }

    /**
     * Reset transformation to identity
     */
    public void resetTransform() {
        if (!initialized) return;
        NanoVGRenderer.resetTransform(NanoVGRenderer.getContext());
    }

    /**
     * Apply translation transformation
     * @param x X translation
     * @param y Y translation
     */
    public void translate(float x, float y) {
        if (!initialized) return;
        NanoVGRenderer.translate(NanoVGRenderer.getContext(), x, y);
    }

    /**
     * Apply rotation transformation
     * @param angle Angle in radians
     */
    public void rotate(float angle) {
        if (!initialized) return;
        NanoVGRenderer.rotate(NanoVGRenderer.getContext(), angle);
    }

    /**
     * Apply scale transformation
     * @param x X scale factor
     * @param y Y scale factor
     */
    public void scale(float x, float y) {
        if (!initialized) return;
        NanoVGRenderer.scale(NanoVGRenderer.getContext(), x, y);
    }

    /**
     * Measure text width
     * @param text Text to measure
     * @param fontSize Font size
     * @return Text width in pixels
     */
    public float getTextWidth(String text, float fontSize) {
        if (!initialized) return 0;

        long vg = NanoVGRenderer.getContext();
        NanoVGRenderer.fontFace(vg, "default");
        NanoVGRenderer.fontSize(vg, fontSize);

        return NanoVGRenderer.textWidth(vg, text);
    }

    /**
     * Set text alignment
     * @param alignment Alignment flags (NVG_ALIGN_*)
     */
    public void setTextAlign(int alignment) {
        if (!initialized) return;
        NanoVGRenderer.textAlign(NanoVGRenderer.getContext(), alignment);
    }

    /**
     * Loads an image and creates a NanoVG image handle
     *
     * @param path Path to the image file (can be a resource identifier string)
     * @param flipY Whether to flip the image vertically
     * @return Image handle that can be used with drawImage, or 0 on failure
     */
    public int createImage(String path, boolean flipY) {
        if (!initialized) return 0;

        long vg = NanoVGRenderer.getContext();
        int flags = flipY ? NanoVG.NVG_IMAGE_FLIPY : 0;

        try {
            Identifier identifier = null;
            if (path.contains(":")) {
                identifier = Identifier.of(path);
            } else {
                identifier = Identifier.of("minecraft", path);
            }

            // Get resource path and convert to file system path
            java.io.InputStream stream = mc.getResourceManager().getResource(identifier).get().getInputStream();

            // Write to temp file that NanoVG can read
            java.io.File tempFile = java.io.File.createTempFile("nvgimage", ".png");
            tempFile.deleteOnExit();

            java.nio.file.Files.copy(
                    stream,
                    tempFile.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

            int imageHandle = NanoVG.nvgCreateImage(vg, tempFile.getAbsolutePath(), flags);

            if (imageHandle == 0) {
                LOGGER.error("Failed to load image: " + path);
                return 0;
            }

            stream.close();
            return imageHandle;
        } catch (Exception e) {
            LOGGER.error("Error loading image: " + path, e);
            return 0;
        }
    }

    /**
     * Draws an image at the specified position
     *
     * @param x X position
     * @param y Y position
     * @param width Image width
     * @param height Image height
     * @param imageHandle Handle returned by createImage
     * @param alpha Opacity (0.0-1.0)
     */
    public void drawImage(float x, float y, float width, float height, int imageHandle, float alpha) {
        if (!initialized || imageHandle == 0) return;

        long vg = NanoVGRenderer.getContext();

        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, width, height);

        NVGPaint imagePaint = NVGPaint.calloc();
        NanoVG.nvgImagePattern(vg, x, y, width, height, 0, imageHandle, alpha, imagePaint);
        NanoVG.nvgFillPaint(vg, imagePaint);
        NanoVG.nvgFill(vg);
        imagePaint.free();
    }

    /**
     * Draws an image at the specified position with rotation
     *
     * @param x X position
     * @param y Y position
     * @param width Image width
     * @param height Image height
     * @param imageHandle Handle returned by createImage
     * @param alpha Opacity (0.0-1.0)
     * @param angle Rotation angle in radians
     */
    public void drawImageRotated(float x, float y, float width, float height, int imageHandle, float alpha, float angle) {
        if (!initialized || imageHandle == 0) return;

        long vg = NanoVGRenderer.getContext();

        saveState();

        translate(x + width/2, y + height/2);
        rotate(angle);
        translate(-(x + width/2), -(y + height/2));

        NanoVG.nvgBeginPath(vg);
        NanoVG.nvgRect(vg, x, y, width, height);

        NVGPaint imagePaint = NVGPaint.calloc();
        NanoVG.nvgImagePattern(vg, x, y, width, height, 0, imageHandle, alpha, imagePaint);
        NanoVG.nvgFillPaint(vg, imagePaint);
        NanoVG.nvgFill(vg);
        imagePaint.free();

        restoreState();
    }

    /**
     * Deletes an image when no longer needed
     *
     * @param imageHandle Handle of the image to delete
     */
    public void deleteImage(int imageHandle) {
        if (!initialized || imageHandle == 0) return;

        long vg = NanoVGRenderer.getContext();
        NanoVG.nvgDeleteImage(vg, imageHandle);
    }
}