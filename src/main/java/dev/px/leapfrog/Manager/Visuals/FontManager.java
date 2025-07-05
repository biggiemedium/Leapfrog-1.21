package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.Font.FontDebugger;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

public class FontManager implements Global {

    private final Map<String, Integer> loadedNanoVGFonts = new HashMap<>();
    private boolean nanoVGFontsInitialized = false;

    public FontManager() {
        try {
            FontUtil.regular18 = FontUtil.create(18, "regular");
            FontUtil.regular20 = FontUtil.create(20, "regular");
            FontUtil.regular22 = FontUtil.create(22, "regular");
            FontUtil.regular24 = FontUtil.create(24, "regular");
            FontUtil.regular16 = FontUtil.create(16, "regular");
            FontUtil.regular14 = FontUtil.create(14, "regular");
            FontUtil.regular12 = FontUtil.create(12, "regular");

            FontUtil.regular_bold18 = FontUtil.create(18, "regular_bold");
            FontUtil.regular_bold20 = FontUtil.create(20, "regular_bold");
            FontUtil.regular_bold22 = FontUtil.create(22, "regular_bold");
            FontUtil.regular_bold24 = FontUtil.create(24, "regular_bold");
            FontUtil.regular_bold16 = FontUtil.create(16, "regular_bold");
            FontUtil.regular_bold14 = FontUtil.create(14, "regular_bold");
            FontUtil.regular_bold12 = FontUtil.create(12, "regular_bold");
            FontUtil.regular_bold26 = FontUtil.create(26, "regular_bold");
            FontUtil.regular_bold36 = FontUtil.create(36, "regular_bold");
            FontUtil.regular_bold46 = FontUtil.create(46, "regular_bold");

        } catch (IOException | FontFormatException e) {
            throw new RuntimeException(e);
        }

        // Initialize NanoVG fonts
        initializeNanoVGFonts();
    }

    // ============= NanoVG Font Management =============

    /**
     * Initialize NanoVG fonts
     */
    public void initializeNanoVGFonts() {
        try {
            loadDefaultNanoVGFont();
            loadAdditionalNanoVGFonts();
            nanoVGFontsInitialized = true;
            LOGGER.info("NanoVG fonts initialized successfully in FontManager.");
        } catch (Exception e) {
            LOGGER.error("Failed to initialize NanoVG fonts: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Load the default NanoVG font with fallback mechanisms
     */
    private void loadDefaultNanoVGFont() {
        long vg = NanoVGRenderer.getContext();
        int fontHandle = -1;

        try {
            fontHandle = loadNanoVGFontWithMultiplePaths(vg, "default", "assets/leapfrog/fonts/regular.ttf");
        } catch (Exception e) {
            LOGGER.error("Error during standard font loading: " + e.getMessage());
        }

        if (fontHandle == -1) {
            LOGGER.error("Failed to load font through standard paths, trying embedded font...");
            fontHandle = FontDebugger.loadFallbackFont(vg);

            if (fontHandle != -1) {
                LOGGER.info("Loaded fallback embedded font successfully");
                loadedNanoVGFonts.put("default", fontHandle);
            } else {
                LOGGER.error("Failed to load any font - text rendering will not work");
            }
        } else {
            LOGGER.info("Default NanoVG font loaded successfully");
            loadedNanoVGFonts.put("default", fontHandle);
        }
    }

    /**
     * Load additional NanoVG fonts for use in the application
     */
    private void loadAdditionalNanoVGFonts() {
        loadNanoVGFontWithEmbeddedFallback("regular", "assets/leapfrog/fonts/regular.ttf");
        loadNanoVGFontWithEmbeddedFallback("regular_bold", "assets/leapfrog/fonts/regular_bold.ttf");

        LOGGER.info("Loaded " + loadedNanoVGFonts.size() + " NanoVG fonts successfully");
    }

    /**
     * Load a NanoVG font with an embedded fallback option
     */
    private boolean loadNanoVGFontWithEmbeddedFallback(String name, String path) {
        long vg = NanoVGRenderer.getContext();

        int fontHandle = loadNanoVGFontWithMultiplePaths(vg, name, path);

        if (fontHandle != -1) {
            loadedNanoVGFonts.put(name, fontHandle);
            LOGGER.info("NanoVG Font '" + name + "' loaded successfully");
            return true;
        }

        // Try embedded fallback
        fontHandle = FontDebugger.loadFallbackFont(vg, name);
        if (fontHandle != -1) {
            loadedNanoVGFonts.put(name, fontHandle);
            LOGGER.info("NanoVG Font '" + name + "' loaded via embedded fallback");
            return true;
        }

        LOGGER.warn("Could not load NanoVG font: " + name);
        return false;
    }

    /**
     * Try loading a NanoVG font using multiple path strategies
     */
    private int loadNanoVGFontWithMultiplePaths(long vg, String name, String primaryPath) {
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
     * Load a custom NanoVG font from specified path
     * @param name Font name for reference
     * @param path Path to font file
     * @return True if font loaded successfully
     */
    public boolean loadNanoVGFont(String name, String path) {
        if (!nanoVGFontsInitialized) return false;

        int fontHandle = loadNanoVGFontWithMultiplePaths(NanoVGRenderer.getContext(), name, path);
        if (fontHandle != -1) {
            loadedNanoVGFonts.put(name, fontHandle);
            LOGGER.info("Custom NanoVG font '" + name + "' loaded successfully");
            return true;
        }

        LOGGER.error("Failed to load custom NanoVG font: " + name);
        return false;
    }

    /**
     * Check if a NanoVG font is loaded by name
     * @param fontName Font name
     * @return True if font exists
     */
    public boolean isNanoVGFontLoaded(String fontName) {
        return loadedNanoVGFonts.containsKey(fontName);
    }

    /**
     * Get all loaded NanoVG font names
     * @return Array of font names
     */
    public String[] getLoadedNanoVGFontNames() {
        return loadedNanoVGFonts.keySet().toArray(new String[0]);
    }

    /**
     * Get NanoVG font handle by name
     * @param fontName Font name
     * @return Font handle or -1 if not found
     */
    public int getNanoVGFontHandle(String fontName) {
        return loadedNanoVGFonts.getOrDefault(fontName, -1);
    }

    /**
     * Check if NanoVG fonts are initialized
     * @return True if initialized, false otherwise
     */
    public boolean areNanoVGFontsInitialized() {
        return nanoVGFontsInitialized;
    }

    /**
     * Clean up NanoVG font resources
     */
    public void shutdown() {
        loadedNanoVGFonts.clear();
        nanoVGFontsInitialized = false;
        LOGGER.info("NanoVG font resources cleaned up.");
    }
}