package dev.px.leapfrog.Manager.Visuals;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.Hud.Impl.NotificationElement;
import dev.px.leapfrog.UI.Notification.Notification;
import dev.px.leapfrog.UI.Notification.NotificationType;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/**
 * @author PX
 * @created 2025-02-27
 */
public class NotificationManager extends HashMap<Notification, Animation> implements Global {

    private NotificationElement notificationElement;

    public NotificationManager() {
        this.notificationElement = Leapfrog.ELEMENT.getElementByClass(NotificationElement.class);
        if (this.notificationElement == null) {
            System.err.println("[NotificationManager] Failed to find NotificationElement. Notifications will not be displayed.");
        }
    }

    /**
     * Adds a notification to be displayed
     * @param notification The notification to display
     */
    public void add(Notification notification) {
        if (notificationElement != null) {
            notificationElement.addNotification(notification);
        }
    }

    /**
     * Shows an information notification
     * @param title The title of the notification
     * @param content The content/message of the notification
     * @param duration Duration in milliseconds to show the notification
     */
    public void info(String title, String content, long duration) {
        add(Notification.Builder.info(title, content, duration));
    }

    /**
     * Shows a warning notification
     * @param title The title of the notification
     * @param content The content/message of the notification
     * @param duration Duration in milliseconds to show the notification
     */
    public void warning(String title, String content, long duration) {
        add(Notification.Builder.warning(title, content, duration));
    }

    /**
     * Shows an error notification
     * @param title The title of the notification
     * @param content The content/message of the notification
     * @param duration Duration in milliseconds to show the notification
     */
    public void error(String title, String content, long duration) {
        add(Notification.Builder.error(title, content, duration));
    }

    /**
     * Shows a success notification
     * @param title The title of the notification
     * @param content The content/message of the notification
     * @param duration Duration in milliseconds to show the notification
     */
    public void success(String title, String content, long duration) {
        add(Notification.Builder.success(title, content, duration));
    }

    /**
     * Shows a popup notification with a short duration
     * @param title The title of the notification
     * @param content The content/message of the notification
     */
    public void popup(String title, String content) {
        add(Notification.Builder.info(title, content, 2000));
    }

}