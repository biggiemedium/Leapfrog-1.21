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
    private Object associatedData;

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
     */
    public void setShouldRemove(boolean shouldRemove) {
        this.shouldRemove = shouldRemove;
    }

    /**
     * Checks if this notification should be removed
     */
    public boolean shouldRemove() {
        return shouldRemove || (!demo && timer.passed(duration));
    }

    /**
     * Gets the current position
     */
    public Vec2d getPosition() {
        return position;
    }

    /**
     * Sets the current position
     */
    public void setPosition(Vec2d position) {
        this.position = position;
    }

    /**
     * Gets the target position
     */
    public Vec2d getTargetPosition() {
        return targetPosition;
    }

    /**
     * Sets the target position
     */
    public void setTargetPosition(Vec2d targetPosition) {
        this.targetPosition = targetPosition;
    }

    /**
     * Gets the timer
     */
    public Timer getTimer() {
        return timer;
    }

    /**
     * Gets the notification title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the notification title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the notification content
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the notification content
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Gets the notification type
     */
    public NotificationType getType() {
        return type;
    }

    /**
     * Sets the notification type
     */
    public void setType(NotificationType type) {
        this.type = type;
    }

    /**
     * Gets the notification duration
     */
    public long getDuration() {
        return duration;
    }

    /**
     * Sets the notification duration
     */
    public void setDuration(long duration) {
        this.duration = duration;
    }

    /**
     * Checks if this is a demo notification
     */
    public boolean isDemo() {
        return demo;
    }

    /**
     * Sets whether this is a demo notification
     */
    public void setDemo(boolean demo) {
        this.demo = demo;
    }

    /**
     * Associate custom data with this notification
     */
    public void setAssociatedData(Object data) {
        this.associatedData = data;
    }

    /**
     * Get the associated data
     */
    @SuppressWarnings("unchecked")
    public <T> T getAssociatedData() {
        return (T) associatedData;
    }

    /**
     * Check if this notification has associated data
     */
    public boolean hasAssociatedData() {
        return associatedData != null;
    }
}