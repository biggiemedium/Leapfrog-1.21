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
            Identifier fontId = Identifier.of("leapfrog", "font/regular.ttf");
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
                "assets/leapfrog/font/regular.ttf",
                "/assets/leapfrog/font/regular.ttf",
                "leapfrog/font/regular.ttf",
                "font/regular.ttf",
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
     * Loads an embedded Roboto font as fallback
     * @param vg NanoVG context
     * @return Font handle or -1 if failed
     */
    public static int loadFallbackFont(long vg) {
        try {
            // Roboto Medium TTF (partial font data - replace with full TTF for production)
            byte[] fontData = loadFontResource("assets/leapfrog/font/regular.ttf");
            if (fontData == null) {
                Leapfrog.LOGGER.error("Could not load embedded font resource");
                return -1;
            }

            // Create a temporary file
            Path tempFile = Files.createTempFile("nanovg_fallback_font", ".ttf");
            Files.write(tempFile, fontData);

            // Load the font from the temporary file
            int handle = NanoVG.nvgCreateFont(vg, "default", tempFile.toString());

            // Clean up
            Files.deleteIfExists(tempFile);

            return handle;
        } catch (IOException e) {
            Leapfrog.LOGGER.error("Failed to load fallback font: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Loads a font resource from the classpath
     * @param path Resource path
     * @return Font data bytes or null if not found
     */
    private static byte[] loadFontResource(String path) {
        try (InputStream is = FontDebugger.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                Leapfrog.LOGGER.error("Could not find font resource: " + path);
                return null;
            }

            return is.readAllBytes();
        } catch (IOException e) {
            Leapfrog.LOGGER.error("Error loading font resource: " + e.getMessage());
            return null;
        }
    }
}
