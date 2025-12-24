package dev.px.leapfrog.Util.Constructors.Notificiation.Impl;

import dev.px.leapfrog.Util.Constructors.Notificiation.Notification;

/**
 * System tray notification that appears in the bottom-right corner
 * No sliding animation - appears instantly
 */
public class SystemTrayNotification extends Notification {

    public SystemTrayNotification(String title, String text, long duration) {
        super(title, text, duration);
    }

    @Override
    protected void initializeOffscreenPosition() {
        // Start at target position (no slide animation)
        this.initialX = 0;
        this.initialY = 0;
        this.currentX = initialX;
        this.currentY = initialY;
    }

    @Override
    public NotificationType getType() {
        return NotificationType.SYSTEM_TRAY;
    }

    @Override
    protected boolean shouldSlide() {
        return false; // Disable sliding animation for system tray
    }
}
