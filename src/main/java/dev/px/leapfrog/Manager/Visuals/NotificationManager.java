package dev.px.leapfrog.Manager.Visuals;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render2DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Notification.Notification;
import dev.px.leapfrog.UI.Notification.NotificationType;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.util.Identifier;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages notification display and animations
 */
public class NotificationManager implements Global {

    private final List<NotificationEntry> activeNotifications = new ArrayList<>();
    private final int maxNotifications = 8;
    private final float spacing = 8.0f;
    private final long defaultDuration = 3000L;
    private final float animationDuration = 250f;
    private float notificationWidth = 240.0f;
    private float notificationHeight = 50.0f;
    private final float progressBarHeight = 2.5f;

    /**
     * Data class to pair a notification with its animation
     */
    private static class NotificationEntry {
        private final Notification notification;
        private final Animation animation;
        private boolean exitStarted = false;

        public NotificationEntry(Notification notification, Animation animation) {
            this.notification = notification;
            this.animation = animation;
        }

        public Notification getNotification() {
            return notification;
        }

        public Animation getAnimation() {
            return animation;
        }

        public boolean isExitStarted() {
            return exitStarted;
        }

        public void setExitStarted(boolean exitStarted) {
            this.exitStarted = exitStarted;
        }
    }

    /**
     * Creates a new notification manager
     */
    public NotificationManager() {
        Leapfrog.EVENT_BUS.register(this);
    }

    /**
     * Creates a builder for a new notification
     * @return New notification builder
     */
    public NotificationBuilder create() {
        return new NotificationBuilder();
    }

    /**
     * Builder class for creating notifications with a fluent API
     */
    public class NotificationBuilder {
        private String title = "Notification";
        private String content = "";
        private NotificationType type = NotificationType.INFO;
        private long duration = defaultDuration;
        private boolean demo = false;

        /**
         * Sets the notification title
         * @param title Title text
         * @return This builder for method chaining
         */
        public NotificationBuilder title(String title) {
            this.title = title;
            return this;
        }

        /**
         * Sets the notification content
         * @param content Content text
         * @return This builder for method chaining
         */
        public NotificationBuilder content(String content) {
            this.content = content;
            return this;
        }

        /**
         * Sets the notification type
         * @param type Notification type
         * @return This builder for method chaining
         */
        public NotificationBuilder type(NotificationType type) {
            this.type = type;
            return this;
        }

        /**
         * Sets the notification duration
         * @param duration Duration in milliseconds
         * @return This builder for method chaining
         */
        public NotificationBuilder duration(long duration) {
            this.duration = duration;
            return this;
        }

        /**
         * Marks the notification as a demo (won't auto-remove)
         * @return This builder for method chaining
         */
        public NotificationBuilder demo() {
            this.demo = true;
            return this;
        }

        /**
         * Shows the notification
         * @return The created notification
         */
        public Notification show() {
            return NotificationManager.this.show(title, content, type, duration, demo);
        }
    }

    /**
     * Shows a new notification with the specified duration
     * @param title Notification title
     * @param content Notification content
     * @param type Notification type
     * @param duration Duration in milliseconds
     * @return The created notification
     */
    public Notification show(String title, String content, NotificationType type, long duration) {
        return show(title, content, type, duration, false);
    }

    /**
     * Shows a new notification with the default duration
     * @param title Notification title
     * @param content Notification content
     * @param type Notification type
     * @return The created notification
     */
    public Notification show(String title, String content, NotificationType type) {
        return show(title, content, type, defaultDuration, false);
    }

    /**
     * Shows a new notification with specified parameters
     * @param title Notification title
     * @param content Notification content
     * @param type Notification type
     * @param duration Duration in milliseconds
     * @param demo Whether this is a demo notification
     * @return The created notification
     */
    public Notification show(String title, String content, NotificationType type, long duration, boolean demo) {
        if (activeNotifications.size() >= maxNotifications && !demo) {
            remove(activeNotifications.get(0).getNotification());
        }

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        Notification notification = new Notification(title, content, type, duration, demo);
        Animation animation = new Animation(animationDuration, true, Easing.BACK_OUT);

        float targetY = screenHeight - notificationHeight - 15.0f - (activeNotifications.size() * (notificationHeight + spacing));

        Vec2d offScreenPos = new Vec2d(screenWidth, targetY);
        Vec2d onScreenPos = new Vec2d(screenWidth - notificationWidth - 15.0f, targetY);

        notification.setPosition(offScreenPos);
        notification.setTargetPosition(onScreenPos);

        NotificationEntry entry = new NotificationEntry(notification, animation);
        activeNotifications.add(entry);
        recalculatePositions();

        return notification;
    }

    /**
     * Removes a specific notification
     * @param notification Notification to remove
     */
    public void remove(Notification notification) {
        if (notification == null) return;

        for (NotificationEntry entry : activeNotifications) {
            if (entry.getNotification() == notification && !entry.isExitStarted()) {
                entry.getAnimation().setState(false);
                entry.setExitStarted(true);
                notification.setShouldRemove(true);
                break;
            }
        }
    }

    /**
     * Clears all notifications
     */
    public void clear() {
        for (NotificationEntry entry : new ArrayList<>(activeNotifications)) {
            remove(entry.getNotification());
        }
    }

    /**
     * Recalculates target positions for all notifications
     */
    private void recalculatePositions() {
        int screenHeight = mc.getWindow().getScaledHeight();
        int screenWidth = mc.getWindow().getScaledWidth();

        for (int i = 0; i < activeNotifications.size(); i++) {
            NotificationEntry entry = activeNotifications.get(i);
            Notification notification = entry.getNotification();
            float targetY = screenHeight - notificationHeight - 15.0f - (i * (notificationHeight + spacing));

            notification.setTargetPosition(new Vec2d(screenWidth - notificationWidth - 15.0f, targetY));
        }
    }

    /**
     * Updates all notifications (positions, animations, removals)
     */
    public void update() {
        if (activeNotifications.isEmpty()) return;

        int screenWidth = mc.getWindow().getScaledWidth();
        List<NotificationEntry> toRemove = new ArrayList<>();

        for (NotificationEntry entry : activeNotifications) {
            Notification notification = entry.getNotification();
            Animation animation = entry.getAnimation();

            if (!notification.isDemo() && notification.getTimer().passed(notification.getDuration()) && !entry.isExitStarted()) {
                animation.setState(false);
                entry.setExitStarted(true);
                notification.setShouldRemove(true);
            }

            Vec2d targetPos = notification.getTargetPosition();
            if (targetPos == null) continue;

            double animFactor = animation.getAnimationFactor();
            float onScreenX = (float) targetPos.x;
            float offScreenX = screenWidth;

            float xPos;
            if (animation.getState()) {
                xPos = (float)(offScreenX - (offScreenX - onScreenX) * animFactor);
            } else {
                xPos = (float)(onScreenX + (offScreenX - onScreenX) * (1.0 - animFactor));

                if (animFactor < 0.05 && entry.isExitStarted()) {
                    toRemove.add(entry);
                }
            }

            float yPos = (float)targetPos.y;
            notification.setPosition(new Vec2d(xPos, yPos));
        }

        if (!toRemove.isEmpty()) {
            activeNotifications.removeAll(toRemove);
            recalculatePositions();
        }
    }

    /**
     * Gets the number of active notifications
     * @return Count of active notifications
     */
    public int getNotificationCount() {
        return activeNotifications.size();
    }

    /**
     * Gets all active notification entries
     * @return List of notification entries
     */
    public List<NotificationEntry> getActiveNotifications() {
        return new ArrayList<>(activeNotifications);
    }

    /**
     * Sets the notification dimensions
     * @param width Notification width
     * @param height Notification height
     */
    public void setNotificationSize(float width, float height) {
        this.notificationWidth = width;
        this.notificationHeight = height;
    }

    /**
     * Gets the notification width
     * @return Notification width
     */
    public float getNotificationWidth() {
        return notificationWidth;
    }

    /**
     * Gets the notification height
     * @return Notification height
     */
    public float getNotificationHeight() {
        return notificationHeight;
    }

    /**
     * Renders notifications on screen
     */
    @Subscribe
    public void render2D(Render2DEvent event) {
        update();

        if (activeNotifications.isEmpty()) return;

        try {
            Leapfrog.NANOVG.beginRender();
            for(NotificationEntry entry : this.activeNotifications) {
                Notification notification = entry.getNotification();
                Animation animation = entry.getAnimation();

                float x = (float) notification.getPosition().x;
                float y = (float) notification.getPosition().y;
                float alpha = (float) animation.getAnimationFactor();

                drawNotificationNanoVG(notification, x, y, alpha);
            }
            Leapfrog.NANOVG.endRender();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Draws the notification using NanoVG
     */
    private void drawNotificationNanoVG(Notification notification, float x, float y, float alpha) {
        if (Leapfrog.NANOVG == null || !Leapfrog.NANOVG.isInitialized()) return;

        Color typeColor = getNotificationTypeColor(notification.getType(), alpha);
        Color bgColor = new Color(26, 26, 26, (int) (240 * alpha));

        Leapfrog.NANOVG.saveState();

        // Main background with glass effect
        Leapfrog.NANOVG.drawGlassPanel(
                x, y,
                notificationWidth, notificationHeight,
                8, bgColor, new Color(255, 255, 255, (int)(30 * alpha)),
                1, 10
        );

        // Left accent border
        Leapfrog.NANOVG.drawRoundedRect(
                x, y,
                4, notificationHeight,
                0, typeColor
        );

        // Get icon path based on notification type
        String iconPath = getIconPath(notification.getType());
        Identifier iconId = Identifier.of("leapfrog", iconPath);

        // Icon size and position
        float iconSize = 16.0f;
        float iconX = x + 12;
        float iconY = y + (notificationHeight - iconSize) * 0.5f;

        // Draw icon
        long vg = Leapfrog.NANOVG.getContext();
        int imageId = Leapfrog.NANOVG.createImage(iconId.toString(), false);
        if (imageId != 0) {
            Leapfrog.NANOVG.drawImage(iconX, iconY, iconSize, iconSize, imageId, alpha);
        }

        // Title text with shadow
        float textX = x + 36;
        Leapfrog.NANOVG.drawTextWithShadow(
                notification.getTitle(),
                textX, y + 18,
                16,
                new Color(255, 255, 255, (int)(255 * alpha)),
                new Color(0, 0, 0, (int)(100 * alpha)),
                1
        );

        // Content text
        String content = notification.getContent();
        if (content != null && !content.isEmpty()) {
            Leapfrog.NANOVG.drawText(
                    content,
                    textX, y + 35,
                    13,
                    new Color(200, 200, 200, (int)(220 * alpha))
            );
        }

        // Progress bar
        if (!notification.isDemo()) {
            long elapsed = notification.getTimer().getTime();
            long duration = notification.getDuration();
            float progress = 1.0f - Math.min(1.0f, (float)elapsed / duration);

            // Progress bar background
            Leapfrog.NANOVG.drawRoundedRect(
                    x + 8,
                    y + notificationHeight - progressBarHeight - 4,
                    notificationWidth - 16,
                    progressBarHeight,
                    progressBarHeight / 2,
                    new Color(40, 40, 40, (int)(150 * alpha))
            );

            // Progress bar fill with gradient
            if (progress > 0.01f) {
                Color startColor = typeColor;
                Color endColor = brightenColor(typeColor, 0.2f);

                Leapfrog.NANOVG.drawGradientRect(
                        x + 8,
                        y + notificationHeight - progressBarHeight - 4,
                        (notificationWidth - 16) * progress,
                        progressBarHeight,
                        startColor,
                        endColor
                );
            }
        }

        // Optional close button in top-right corner
        float closeSize = 8;
        float closeX = x + notificationWidth - 16;
        float closeY = y + 14;

        Leapfrog.NANOVG.drawCircle(
                closeX, closeY,
                closeSize,
                new Color(150, 150, 150, (int)(180 * alpha))
        );

        // X mark inside close button
        float lineSize = closeSize * 0.6f;
        Leapfrog.NANOVG.drawLine(
                closeX - lineSize/2, closeY - lineSize/2,
                closeX + lineSize/2, closeY + lineSize/2,
                new Color(30, 30, 30, (int)(220 * alpha)),
                1.5f
        );
        Leapfrog.NANOVG.drawLine(
                closeX - lineSize/2, closeY + lineSize/2,
                closeX + lineSize/2, closeY - lineSize/2,
                new Color(30, 30, 30, (int)(220 * alpha)),
                1.5f
        );

        Leapfrog.NANOVG.restoreState();
    }

    /**
     * Returns the appropriate icon path for a notification type
     */
    private String getIconPath(NotificationType type) {
        switch (type) {
            case SUCCESS:
                return "images/success.png";
            case ERROR:
                return "images/error.png";
            case WARNING:
                return "images/warning.png";
            case INFO:
            default:
                return "images/info.png";
        }
    }

    /**
     * Gets appropriate color for notification type, using client accent colors for info
     */
    private Color getNotificationTypeColor(NotificationType type, float alpha) {
        Color accentColor = Leapfrog.COLOR.getClientColor().getMainColor();

        switch (type) {
            case SUCCESS:
                return new Color(76, 175, 80, (int) (255 * alpha));
            case ERROR:
                return new Color(244, 67, 54, (int) (255 * alpha));
            case WARNING:
                return new Color(255, 152, 0, (int) (255 * alpha));
            case INFO:
            default:
                return new Color(
                        accentColor.getRed(),
                        accentColor.getGreen(),
                        accentColor.getBlue(),
                        (int) (255 * alpha)
                );
        }
    }

    /**
     * Brightens a color by the specified factor
     */
    private Color brightenColor(Color color, float factor) {
        int r = Math.min(255, (int)(color.getRed() * (1 + factor)));
        int g = Math.min(255, (int)(color.getGreen() * (1 + factor)));
        int b = Math.min(255, (int)(color.getBlue() * (1 + factor)));
        return new Color(r, g, b, color.getAlpha());
    }
}