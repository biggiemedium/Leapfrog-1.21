package dev.px.leapfrog.UI.Notification;

import dev.px.leapfrog.Util.Math.timer.Timer;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec2d;

/**
 * Represents an on-screen notification
 */
public class Notification {

    private String title;
    private String content;
    private Vec2d position;
    private Vec2d targetPosition;
    private NotificationType type;
    private long duration;
    private Timer timer;
    private boolean demo;
    private boolean shouldRemove;

    /**
     * Creates a new notification
     * @param title The title of the notification
     * @param content The content of the notification
     * @param type The type of notification
     * @param duration How long the notification should stay on screen
     * @param demo Whether this is a demo notification that won't auto-remove
     */
    public Notification(String title, String content, NotificationType type, long duration, boolean demo) {
        this.title = title;
        this.content = content;
        this.type = type;
        this.duration = duration;
        this.demo = demo;
        this.position = new Vec2d(0, 0);
        this.targetPosition = new Vec2d(0, 0);
        this.timer = new Timer();
        this.timer.reset();
    }

    /**
     * Sets whether this notification should be removed
     * @param shouldRemove True if should remove
     */
    public void setShouldRemove(boolean shouldRemove) {
        this.shouldRemove = shouldRemove;
    }

    /**
     * Checks if this notification should be removed
     * @return True if should be removed
     */
    public boolean shouldRemove() {
        return shouldRemove || (!demo && timer.passed(duration));
    }

    /**
     * Gets the current position
     * @return Position vector
     */
    public Vec2d getPosition() {
        return position;
    }

    /**
     * Sets the current position
     * @param position New position
     */
    public void setPosition(Vec2d position) {
        this.position = position;
    }

    /**
     * Gets the target position
     * @return Target position vector
     */
    public Vec2d getTargetPosition() {
        return targetPosition;
    }

    /**
     * Sets the target position
     * @param targetPosition New target position
     */
    public void setTargetPosition(Vec2d targetPosition) {
        this.targetPosition = targetPosition;
    }

    /**
     * Gets the timer
     * @return Timer instance
     */
    public Timer getTimer() {
        return timer;
    }

    /**
     * Gets the notification title
     * @return Title string
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the notification title
     * @param title New title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the notification content
     * @return Content string
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the notification content
     * @param content New content
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Gets the notification type
     * @return NotificationType enum
     */
    public NotificationType getType() {
        return type;
    }

    /**
     * Sets the notification type
     * @param type New notification type
     */
    public void setType(NotificationType type) {
        this.type = type;
    }

    /**
     * Gets the notification duration
     * @return Duration in milliseconds
     */
    public long getDuration() {
        return duration;
    }

    /**
     * Sets the notification duration
     * @param duration New duration in milliseconds
     */
    public void setDuration(long duration) {
        this.duration = duration;
    }

    /**
     * Checks if this is a demo notification
     * @return True if demo
     */
    public boolean isDemo() {
        return demo;
    }

    /**
     * Sets whether this is a demo notification
     * @param demo Demo state
     */
    public void setDemo(boolean demo) {
        this.demo = demo;
    }
}