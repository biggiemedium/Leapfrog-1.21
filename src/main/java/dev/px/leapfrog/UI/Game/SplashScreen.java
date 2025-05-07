package dev.px.leapfrog.UI.Game;

import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import java.awt.Color;

/**
 * Custom splash screen overlay that displays during client startup
 * Based on the LeapFrog 1.8.9 splash screen
 * @see net.minecraft.client.gui.screen.SplashOverlay
 */
@Environment(EnvType.CLIENT)
@Beta
public class SplashScreen extends Overlay {

    private static final Identifier SPLASH_IMAGE = Identifier.of("leapfrog", "splash.png");
    private static final int LOGO_WIDTH = 1920;
    private static final int LOGO_HEIGHT = 1080;

    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final Animation progressAnimation = new Animation(1000f, false, Easing.SINE_OUT);
    private final PopProgress progress = new PopProgress("Starting Client...");

    private boolean initialized = false;
    private long startTime;

    /**
     * Initializes the splash screen
     */
    public void init() {
        if (!initialized) {
            startTime = System.currentTimeMillis();
            progressAnimation.setState(true);
            initialized = true;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (!initialized) {
            init();
        }

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        // Draw splash background
        context.drawTexture(
                SPLASH_IMAGE,
                0,
                0,
                0,
                0,
                screenWidth,
                screenHeight,
                LOGO_WIDTH,
                LOGO_HEIGHT
        );

        // Draw progress bar
        drawProgressBar(context, screenWidth, screenHeight);

        // Ensure rendering is complete
        mc.getFramebuffer().beginWrite(true);
    }

    /**
     * Draws the progress bar and status text
     */
    private void drawProgressBar(DrawContext context, int screenWidth, int screenHeight) {
        float progressPercent = progress.getProgress() / 100.0f;

        // Calculate progress bar dimensions
        float rectWidth = screenWidth * 0.6f;
        float rectHeight = 10;
        float roundX = (screenWidth / 2f - rectWidth / 2f);
        float roundY = screenHeight - 100;

        // Calculate animation progress
        double animFactor = progressAnimation.getAnimationFactor();
        float progressWidth = (float) (rectWidth * animFactor * progressPercent);

        // Draw background bar
        drawRoundedRect(context, roundX, roundY, rectWidth, rectHeight, rectHeight / 2f, new Color(60, 60, 60, 120));

        // Draw progress fill
        drawRoundedRect(context, roundX, roundY, progressWidth, rectHeight, rectHeight / 2f, new Color(172, 249, 201, 130));

        // Draw progress text
        String progressText = Math.min((int) (progressPercent * 100), 100) == 100
                ? "Authenticating..."
                : "Loading... " + Math.min((int) (progressPercent * 100), 100) + "%";

        int textWidth = mc.textRenderer.getWidth(progressText);
        int textX = (screenWidth / 2) - (textWidth / 2);
        int textY = (int) roundY - 15;

        context.drawText(
                mc.textRenderer,
                progressText,
                textX,
                textY,
                new Color(60, 60, 60, 120).getRGB(),
                true
        );
    }

    /**
     * Draws a rounded rectangle on the screen
     */
    private void drawRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, Color color) {
        // Simple implementation - in a real scenario you would use shaders for rounded corners
        context.fill(
                (int) x,
                (int) y,
                (int) (x + width),
                (int) (y + height),
                color.getRGB()
        );
    }

    /**
     * Updates the progress display
     * @param message The message to display
     * @param progressValue The new progress value (0-100)
     */
    public void updateProgress(String message, int progressValue) {
        progress.setDisplayText(message);
        progress.setProgress(MathHelper.clamp(progressValue, 0, 100));
        progressAnimation.setState(true); // Trigger animation
    }

    /**
     * Increments the progress with a new message
     * @param message The message to display
     */
    public void incrementProgress(String message) {
        progress.increment(message);
        progressAnimation.setState(true); // Trigger animation
    }

    /**
     * Tracks and manages progress state and display text
     */
    private class PopProgress {
        private int progress;
        private String displayText;

        /**
         * Creates a new progress tracker with initial display text
         * @param displayText The text to display
         */
        public PopProgress(String displayText) {
            this.progress = 0;
            this.displayText = displayText;
        }

        /**
         * Increments the progress counter and updates the display text
         * @param message The new message to display
         */
        public void increment(String message) {
            this.progress = Math.min(100, this.progress + 5);
            this.displayText = message;
        }

        /**
         * Gets the current progress value
         * @return Progress value (0-100)
         */
        public int getProgress() {
            return progress;
        }

        /**
         * Sets the progress value directly
         * @param progress The new progress value (0-100)
         */
        public void setProgress(int progress) {
            this.progress = MathHelper.clamp(progress, 0, 100);
        }

        /**
         * Gets the current display text
         * @return The display text
         */
        public String getDisplayText() {
            return displayText;
        }

        /**
         * Sets the display text
         * @param displayText The new text to display
         */
        public void setDisplayText(String displayText) {
            this.displayText = displayText;
        }
    }
}