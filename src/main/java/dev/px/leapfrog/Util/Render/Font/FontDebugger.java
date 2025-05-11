package dev.px.leapfrog.Util.Render.Font;

import dev.px.leapfrog.Leapfrog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.lwjgl.nanovg.NanoVG;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class FontDebugger {

    /**
     * Attempts to locate and load a font file through multiple methods
     * @return Path to the font if found, null otherwise
     */
    public static String findFont() {
        Leapfrog.LOGGER.info("Beginning font path debug...");

        // Try with the resource manager
        try {
            ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
            Identifier fontId = Identifier.of("leapfrog", "fonts/regular.ttf");
            Optional<Resource> resource = resourceManager.getResource(fontId);

            if (resource.isPresent()) {
                try (InputStream stream = resource.get().getInputStream()) {
                    // Create a temporary file
                    Path tempFile = Files.createTempFile("nanovg_font", ".ttf");
                    Files.copy(stream, tempFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    Leapfrog.LOGGER.info("Found font through ResourceManager, saved to: " + tempFile);
                    return tempFile.toString();
                }
            } else {
                Leapfrog.LOGGER.info("Could not find font through ResourceManager");
            }
        } catch (Exception e) {
            Leapfrog.LOGGER.error("Error trying ResourceManager: " + e.getMessage());
        }

        // Try common paths
        String[] paths = {
                "assets/leapfrog/fonts/regular.ttf",
                "/assets/leapfrog/fonts/regular.ttf",
                "leapfrog/fonts/regular.ttf",
                "fonts/regular.ttf",
                "regular.ttf"
        };

        for (String path : paths) {
            try {
                ClassLoader classLoader = FontDebugger.class.getClassLoader();
                InputStream stream = classLoader.getResourceAsStream(path);

                if (stream != null) {
                    Path tempFile = Files.createTempFile("nanovg_font", ".ttf");
                    Files.copy(stream, tempFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    stream.close();
                    Leapfrog.LOGGER.info("Found font at path: " + path + ", saved to: " + tempFile);
                    return tempFile.toString();
                } else {
                    Leapfrog.LOGGER.info("Path not found: " + path);
                }
            } catch (Exception e) {
                Leapfrog.LOGGER.error("Error checking path " + path + ": " + e.getMessage());
            }
        }

        return null;
    }

    /**
     * Loads an embedded font by name as fallback
     * @param vg NanoVG context
     * @param fontName Name of the font to load
     * @return Font handle or -1 if failed
     */
    public static int loadFallbackFont(long vg, String fontName) {
        try {
            // Try to load the font using resource manager
            ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
            String fontPath = "assets/leapfrog/fonts/" + fontName.toLowerCase().replace(" ", "_") + ".ttf";

            // Try standardized paths for all fonts
            String[] pathOptions = {
                    fontPath,
                    "assets/leapfrog/fonts/" + fontName + ".ttf",
                    "fonts/" + fontName.toLowerCase().replace(" ", "_") + ".ttf",
                    "assets/minecraft/fonts/" + fontName.toLowerCase().replace(" ", "_") + ".ttf",
                    "assets/leapfrog/fonts/" + fontName.toLowerCase().replace(" ", "_") + ".ttf"
            };

            for (String path : pathOptions) {
                InputStream is = FontDebugger.class.getClassLoader().getResourceAsStream(path);
                if (is != null) {
                    byte[] fontData = is.readAllBytes();
                    is.close();

                    // Create a temporary file from the font data
                    Path tempFile = Files.createTempFile("nanovg_font_" + fontName.replaceAll("\\s+", "_"), ".ttf");
                    Files.write(tempFile, fontData);

                    // Load the font
                    int handle = NanoVG.nvgCreateFont(vg, fontName, tempFile.toString());

                    // Clean up
                    try {
                        Files.deleteIfExists(tempFile);
                    } catch (Exception e) {
                        // Ignore cleanup errors
                    }

                    if (handle != -1) {
                        Leapfrog.LOGGER.info("Successfully loaded font " + fontName + " from " + path);
                        return handle;
                    }
                }
            }

            // If we get here, we couldn't load the font
            Leapfrog.LOGGER.error("Could not load font: " + fontName);
            return -1;

        } catch (IOException e) {
            Leapfrog.LOGGER.error("Failed to load font " + fontName + ": " + e.getMessage());
            return -1;
        }
    }

    /**
     * Loads the default font as fallback
     * @param vg NanoVG context
     * @return Font handle or -1 if failed
     */
    public static int loadFallbackFont(long vg) {
        return loadFallbackFont(vg, "regular");
    }
}