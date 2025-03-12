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
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Identifier;

public class NotificationManager implements Global {

    private final List<NotificationEntry> activeNotifications = new ArrayList<>();
    private int maxNotifications = 5;
    private final float spacing = 5.0f;
    private final long defaultDuration = 3000L;
    private final float animationDuration = 300f;
    private float notificationWidth = 200.0f;
    private float notificationHeight = 40.0f;
    private final float progressBarHeight = 3f;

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
     * Shows a new notification with the specified duration
     */
    public Notification show(String title, String content, NotificationType type, long duration) {
        return show(title, content, type, duration, false);
    }

    /**
     * Shows a new notification with the default duration
     */
    public Notification show(String title, String content, NotificationType type) {
        return show(title, content, type, defaultDuration, false);
    }

    /**
     * Shows a new notification with specified parameters
     */
    public Notification show(String title, String content, NotificationType type, long duration, boolean demo) {
        final int screenWidth = mc.getWindow().getScaledWidth();
        final int screenHeight = mc.getWindow().getScaledHeight();

        Notification notification = new Notification(title, content, type, duration, demo);
        Animation animation = new Animation(animationDuration, true, Easing.SINE_IN_OUT);

        float targetY = screenHeight - notificationHeight - 5.0f - (activeNotifications.size() * (notificationHeight + spacing));

        Vec2d offScreenPos = new Vec2d(screenWidth + notificationWidth, targetY);
        Vec2d onScreenPos = new Vec2d(screenWidth - notificationWidth - 5.0f, targetY);

        notification.setPosition(offScreenPos);
        notification.setTargetPosition(onScreenPos);

        NotificationEntry entry = new NotificationEntry(notification, animation);
        activeNotifications.add(entry);

        if (activeNotifications.size() > maxNotifications) {
            remove(activeNotifications.get(0).getNotification());
        }

        recalculatePositions();
        return notification;
    }

    /**
     * Removes a specific notification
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
        final int screenHeight = mc.getWindow().getScaledHeight();

        for (int i = 0; i < activeNotifications.size(); i++) {
            NotificationEntry entry = activeNotifications.get(i);
            Notification notification = entry.getNotification();
            float targetY = screenHeight - notificationHeight - 5.0f - (i * (notificationHeight + spacing));

            Vec2d currentTarget = notification.getTargetPosition();
            notification.setTargetPosition(new Vec2d(currentTarget.x, targetY));
        }
    }

    /**
     * Updates all notifications (positions, animations, removals)
     */
    public void update() {
        if (activeNotifications.isEmpty()) return;

        final int screenWidth = mc.getWindow().getScaledWidth();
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
            float onScreenX = screenWidth - notificationWidth - 5.0f;
            float offScreenX = screenWidth + notificationWidth;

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
     * Sets the maximum number of notifications
     */
    public void setMaxNotifications(int maxNotifications) {
        this.maxNotifications = maxNotifications;
    }

    /**
     * Gets the maximum number of notifications
     */
    public int getMaxNotifications() {
        return maxNotifications;
    }

    /**
     * Sets the notification dimensions
     */
    public void setNotificationSize(float width, float height) {
        this.notificationWidth = width;
        this.notificationHeight = height;
    }

    /**
     * Gets the current notification width
     */
    public float getNotificationWidth() {
        return notificationWidth;
    }

    /**
     * Gets the current notification height
     */
    public float getNotificationHeight() {
        return notificationHeight;
    }

    /**
     * Gets the number of active notifications
     */
    public int getNotificationCount() {
        return activeNotifications.size();
    }

    /**
     * Renders notifications on screen
     */
    @Subscribe
    public void render2D(Render2DEvent event) {
        renderNotification(event, false);
    }

    /**
     * Renders notifications, optionally filtering for demo notifications
     */
    public void renderNotification(Render2DEvent event, boolean demo) {
        update();

        if (activeNotifications.isEmpty()) return;

        for (NotificationEntry entry : new ArrayList<>(activeNotifications)) {
            Notification notification = entry.getNotification();
            Animation animation = entry.getAnimation();

            if (demo != notification.isDemo()) continue;

            float x = (float) notification.getPosition().x;
            float y = (float) notification.getPosition().y;
            float alpha = (float)animation.getAnimationFactor();

            RenderUtil.drawRoundedRectShader(event.getContext().getMatrices(), x, y,
                    notificationWidth, notificationHeight, 5, alpha, new Color(20, 20, 20));

            drawNotificationContent(event, notification, x, y, alpha);
        }
    }

    /**
     * Draws the content of a notification
     */
    private void drawNotificationContent(Render2DEvent event, Notification notification, float x, float y, float alpha) {
        Identifier identifier;
        switch (notification.getType()) {
            case SUCCESS:
                identifier = Identifier.of("leapfrog", "images/icons/success.png");
                break;
            case ERROR:
                identifier = Identifier.of("leapfrog", "images/icons/error.png");
                break;
            case WARNING:
                identifier = Identifier.of("leapfrog", "images/icons/warning.png");
                break;
            case INFO:
                identifier = Identifier.of("leapfrog", "images/icons/info.png");
            default:
                identifier = Identifier.of("leapfrog", "images/icons/info.png");
                break;
        }

        float iconSize = 20.0f;
        float iconX = x + 10;
        float iconY = y + (notificationHeight - iconSize) / 2 - 5;
        RenderUtil.drawTexturedRect(event.getContext().getMatrices(), identifier, iconX, iconY, iconSize, iconSize);

        float textX = iconX + iconSize + 10;
        float titleY = y + 3;
        FontUtil.regular_bold24.drawString(event.getContext().getMatrices(), notification.getTitle(), textX, titleY, new Color(255, 255, 255, (int)(alpha * 255)).getRGB());

        float contentY = titleY + FontUtil.regular24.getFontHeight("A") + 5;
        FontUtil.regular14.drawString(event.getContext().getMatrices(), notification.getContent(), textX, contentY, new Color(200, 200, 200, (int)(alpha * 255)).getRGB());

        if (!notification.isDemo()) {
            long elapsed = notification.getTimer().getTime();
            long duration = notification.getDuration();
            float progress = 1.0f - Math.min(1.0f, (float)elapsed / duration);

            float progressBarY = y + notificationHeight - progressBarHeight;
            float progressWidth = Math.min(notificationWidth, notificationWidth * progress);

            RenderUtil.drawRoundedRectShaderClientColor(
                    event.getContext().getMatrices(),
                    x,
                    progressBarY,
                    progressWidth,
                    progressBarHeight,
                    2,
                    alpha
            );
        }
    }
}