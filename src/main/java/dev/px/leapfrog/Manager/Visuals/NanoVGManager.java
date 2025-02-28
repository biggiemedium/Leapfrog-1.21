package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.NanoVG.NanoVGRenderer;

/**
 * @author PX
 * @version 1.0
 * @date 2025-02-27
 */
public class NanoVGManager implements Global {

    private boolean initialized = false;

    /**
     * Initialize the NanoVG manager
     */
    public NanoVGManager() {
        try {
            NanoVGRenderer.init();
            initialized = true;
            LOGGER.info("NanoVGManager initialized successfully.");

            // Load default font if needed
            // Uncomment and customize path if you want a default font
            // int fontHandle = NanoVGRenderer.createFont("default", "assets/leapfrog/fonts/roboto.ttf");
            // if (fontHandle == -1) {
            //     Leapfrog.LOGGER.error("Failed to load default font!");
            // }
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

}
