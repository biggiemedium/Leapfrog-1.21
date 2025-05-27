package dev.px.leapfrog.UI.Game;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Release.Beta;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Custom splash screen overlay that displays during client startup
 * Based on the LeapFrog 1.8.9 splash screen
 * @see net.minecraft.client.gui.screen.SplashOverlay
 *
 * Init
 * @see dev.px.leapfrog.mixin.MixinMinecraftClient
 */
@Environment(EnvType.CLIENT)
@Beta
public class SplashScreen extends SplashOverlay implements Global {

    private static final Identifier SPLASH_IMAGE = Identifier.of("leapfrog", "splash.png");
    private static String currentStatus = "Loading...";

    /**
     * Constructor that matches SplashOverlay for compatibility
     */
    public SplashScreen(MinecraftClient client, ResourceReload resourceReload,
                        Consumer<Optional<Throwable>> exceptionHandler, boolean reloading) {
        super(client, resourceReload, exceptionHandler, reloading);
    }

    /**
     * Updates the current loading status text
     */
    public static void setStatus(String status) {
        currentStatus = status;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();

        // Fill background with black
        context.fill(0, 0, width, height, 0xFF000000);

        // Calculate image dimensions with proper aspect ratio
        float aspectRatio = 16.0f / 9.0f;
        int scaledWidth = width;
        int scaledHeight = (int) (width / aspectRatio);

        if (scaledHeight > height) {
            scaledHeight = height;
            scaledWidth = (int) (height * aspectRatio);
        }

        int imageX = (width - scaledWidth) / 2;
        int imageY = (height - scaledHeight) / 2;

        // Draw splash image
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        context.drawTexture(SPLASH_IMAGE, imageX, imageY, 0, 0, scaledWidth, scaledHeight, scaledWidth, scaledHeight);
        RenderSystem.disableBlend();

        // Get progress from parent class through reflection
        float progress = getReloadProgress();

        // Draw loading bar
        int barWidth = Math.min(width / 2, 400);
        int barHeight = 8;
        int barX = (width - barWidth) / 2;
        int barY = height - 40;
        int cornerRadius = 4; // Rounded corner size

        // Draw progress bar background
        drawRoundedRect(context, barX, barY, barWidth, barHeight, cornerRadius, 0xFF333333);

        // Draw progress fill
        int progressWidth = (int) (barWidth * progress);
        if (progressWidth > 0) {
            drawRoundedRect(context, barX, barY, progressWidth, barHeight, cornerRadius, 0xFF00FF00);
        }

        // Draw status text
        context.drawCenteredTextWithShadow(mc.textRenderer, currentStatus, width / 2, barY - 15, 0xFFFFFFFF);

        // Draw version
        String version = Leapfrog.NAME + " " + Leapfrog.VERSION;
        int versionWidth = mc.textRenderer.getWidth(version);
        context.drawTextWithShadow(mc.textRenderer, version, width - versionWidth - 10, height - 15, 0xFFFFFFFF);
    }

    /**
     * Helper method to get progress from parent class
     */
    private float getReloadProgress() {
        try {
            java.lang.reflect.Field progressField = SplashOverlay.class.getDeclaredField("progress");
            progressField.setAccessible(true);
            return MathHelper.clamp((float) progressField.get(this), 0.0f, 1.0f);
        } catch (Exception e) {
            return 0.0f;
        }
    }

    /**
     * Draw a rectangle with rounded corners
     */
    private void drawRoundedRect(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        // Main rectangle
        context.fill(x + radius, y, x + width - radius, y + height, color);

        // Left and right rectangles
        context.fill(x, y + radius, x + radius, y + height - radius, color);
        context.fill(x + width - radius, y + radius, x + width, y + height - radius, color);

        // Four corner circles
        fillCircle(context, x + radius, y + radius, radius, color);
        fillCircle(context, x + width - radius, y + radius, radius, color);
        fillCircle(context, x + width - radius, y + height - radius, radius, color);
        fillCircle(context, x + radius, y + height - radius, radius, color);
    }

    /**
     * Draw a filled circle
     */
    private void fillCircle(DrawContext context, int centerX, int centerY, int radius, int color) {
        int diameter = radius * 2;
        int x = centerX - radius;
        int y = centerY - radius;

        for (int offsetY = 0; offsetY < diameter; offsetY++) {
            for (int offsetX = 0; offsetX < diameter; offsetX++) {
                int dx = offsetX - radius;
                int dy = offsetY - radius;
                if (dx * dx + dy * dy <= radius * radius) {
                    context.fill(x + offsetX, y + offsetY, x + offsetX + 1, y + offsetY + 1, color);
                }
            }
        }
    }
}