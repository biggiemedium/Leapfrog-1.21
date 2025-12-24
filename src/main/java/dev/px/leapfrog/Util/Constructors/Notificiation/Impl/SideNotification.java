package dev.px.leapfrog. Util. Constructors. Notificiation. Impl;

import dev.px.leapfrog. Util. Constructors.Notificiation. Notification;
import net.minecraft.client.MinecraftClient;

/**
 * Side notification that slides in from the BOTTOM-RIGHT side of the screen
 */
public class SideNotification extends Notification {

    public SideNotification(String title, String text, long duration) {
        super(title, text, duration);
    }

    @Override
    protected void initializeOffscreenPosition() {
        // Start off to the RIGHT (off-screen) but higher up
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc. getWindow() != null) {
            int screenWidth = mc.getWindow().getScaledWidth();
            int screenHeight = mc.getWindow().getScaledHeight();

            // Start beyond right edge
            this.initialX = screenWidth + 300;
            // Start higher up - roughly where it will end up vertically
            this.initialY = screenHeight - 100; // Higher starting position
        } else {
            this.initialX = 1000; // Fallback
            this.initialY = 400;
        }

        this.currentX = initialX;
        this.currentY = initialY;
    }

    @Override
    public NotificationType getType() {
        return NotificationType.SIDE;
    }

    @Override
    protected boolean shouldSlide() {
        return true; // Enable sliding animation
    }
}