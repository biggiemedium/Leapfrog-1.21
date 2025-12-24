package dev.px.leapfrog.Util. Constructors.Notificiation. Impl;

import dev.px.leapfrog.Leapfrog;
import dev. px.leapfrog. Util.Constructors.Notificiation.Notification;
import net.minecraft.client.MinecraftClient;

/**
 * Dropdown notification that appears from the top center of the screen
 * Slides down from above the screen
 */
public class DropdownNotification extends Notification {

    public DropdownNotification(String title, String text, long duration) {
        super(title, text, duration);
    }

    @Override
    protected void initializeOffscreenPosition() {
        // Start above the screen
        this.initialY = -100;

        // Calculate centered X position immediately
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc. getWindow() != null) {
            int screenWidth = mc.getWindow().getScaledWidth();
            int notificationWidth = Leapfrog.NOTIFICATION.getNotificationWidth();
            this.initialX = (screenWidth - notificationWidth) / 2f;
        } else {
            this.initialX = 0;
        }

        this.currentY = initialY;
        this.currentX = initialX;
    }

    @Override
    public NotificationType getType() {
        return NotificationType.DROPDOWN;
    }

    @Override
    protected boolean shouldSlide() {
        return true; // Enable sliding animation
    }
}