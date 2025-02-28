package dev.px.leapfrog.UI.Hud.Impl;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.API.Anchor;
import dev.px.leapfrog.UI.Hud.API.Element;
import dev.px.leapfrog.UI.Notification.Notification;
import dev.px.leapfrog.UI.Notification.NotificationType;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;
import dev.px.leapfrog.Util.Render.Font.FontUtil;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Element.ElementInterface(name = "Notifications", description = "Shows notifications", x = 10, y = 10, anchor = Anchor.TOP_RIGHT)
public class NotificationElement extends Element implements Global {

    private static final int NOTIFICATION_WIDTH = 200;
    private static final int NOTIFICATION_HEIGHT = 35;
    private static final int NOTIFICATION_SPACING = 5;
    private static final int NOTIFICATION_PADDING = 8;
    private static final float NOTIFICATION_RADIUS = 6.0f;
    private static final float ANIMATION_SPEED = 0.2f;

    private final List<Notification> notifications = new ArrayList<>();

    public NotificationElement() {
        super();
        setSize(new Vec2d(NOTIFICATION_WIDTH, NOTIFICATION_HEIGHT));
        this.setToggled(true);
    }

    @Override
    public void render(MatrixStack matrices, double mouseX, double mouseY, float delta) {
        if (!isToggled() || notifications.isEmpty()) return;

        setSize(new Vec2d(NOTIFICATION_WIDTH, (NOTIFICATION_HEIGHT + NOTIFICATION_SPACING) * Math.min(notifications.size(), 5)));

        int offset = 0;
        Iterator<Notification> iterator = notifications.iterator();

        while (iterator.hasNext()) {
            Notification notification = iterator.next();

            if (notification.isExpired() && notification.getAnimationProgress() < 1.0f) {
                notification.setAnimationProgress(Math.min(1.0f, notification.getAnimationProgress() + ANIMATION_SPEED * delta));
            } else if (!notification.isExpired() && notification.getAnimationProgress() > 0.0f) {
                notification.setAnimationProgress(Math.max(0.0f, notification.getAnimationProgress() - ANIMATION_SPEED * delta));
            }

            if (notification.isExpired() && notification.getAnimationProgress() >= 1.0f) {
                iterator.remove();
                continue;
            }

            float animOffset = NOTIFICATION_WIDTH * notification.getAnimationProgress();

            float x = (float)(getPosition().x - NOTIFICATION_WIDTH + animOffset);
            float y = (float)(getPosition().y + offset);

            renderNotification(matrices, notification, x, y);

            offset += NOTIFICATION_HEIGHT + NOTIFICATION_SPACING;

            if (offset >= (NOTIFICATION_HEIGHT + NOTIFICATION_SPACING) * 5) {
                break;
            }
        }
    }

    private void renderNotification(MatrixStack matrices, Notification notification, float x, float y) {
        // Draw background (darker color)
        drawBackground(matrices, x, y, NOTIFICATION_WIDTH, NOTIFICATION_HEIGHT, NOTIFICATION_RADIUS, 230,
                new Color(20, 20, 20), new Color(20, 20, 20),
                new Color(20, 20, 20), new Color(20, 20, 20));

        // Get color based on notification type
        Color typeColor = getColorForType(notification.getType());

        // Draw title text
        HUDFont.drawString(matrices, notification.getTitle(), x + NOTIFICATION_PADDING, y + NOTIFICATION_PADDING,
                new Color(255, 255, 255).getRGB());

        // Draw content text
        FontUtil.regular14.drawString(matrices, notification.getContent(),
                x + NOTIFICATION_PADDING, y + NOTIFICATION_PADDING + HUDFont.getFontHeight("") + 2,
                new Color(200, 200, 200).getRGB());

        // Draw progress bar at the bottom
        float progressWidth = (1 - notification.getProgress()) * NOTIFICATION_WIDTH;
        float progressHeight = 2.0f;
        float progressY = y + NOTIFICATION_HEIGHT - progressHeight;

        // Draw progress bar
        drawBackground(matrices, x, progressY, progressWidth, progressHeight, 0.0f, 255,
                typeColor, typeColor, typeColor, typeColor);
    }

    private Color getColorForType(NotificationType type) {
        switch (type) {
            case INFO:
                return new Color(0, 125, 255); // Blue
            case WARNING:
                return new Color(255, 180, 0); // Orange
            case ERROR:
                return new Color(255, 50, 50); // Red
            case SUCCESS:
                return new Color(50, 200, 50); // Green
            default:
                return new Color(150, 150, 150); // Gray
        }
    }

    /**
     * Adds a notification to the queue
     * @param notification The notification to add
     */
    public void addNotification(Notification notification) {
        notification.show();
        notifications.add(0, notification); // Add to the beginning of the list for newest on top
    }

    /**
     * Clears all active notifications
     */
    public void clearNotifications() {
        notifications.clear();
    }

    /**
     * Gets the current list of active notifications
     * @return List of notifications
     */
    public List<Notification> getNotifications() {
        return notifications;
    }
}