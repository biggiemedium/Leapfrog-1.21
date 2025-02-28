package dev.px.leapfrog.UI.Notification;

import dev.px.leapfrog.Util.Math.Timer;

public class Notification {
    private String title;
    private String content;
    private NotificationType type;
    private long duration;
    private Timer timer;
    private boolean expired;
    private float animationProgress;
    private boolean demo;

    private Notification() {
        this.title = "Notification";
        this.content = "";
        this.type = NotificationType.INFO;
        this.duration = 3000;
        this.timer = new Timer();
        this.expired = false;
        this.animationProgress = 1.0f; // Start with full animation (slide in)
        this.demo = false;
    }

    public void show() {
        timer.reset();
        this.expired = false;
        this.animationProgress = 1.0f;
    }

    public boolean isExpired() {
        return (!demo && timer.passed(duration)) || expired;
    }

    public float getProgress() {
        return Math.max(0, Math.min(1, timer.getTime() / (float)duration));
    }

    // Getters
    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public NotificationType getType() {
        return type;
    }

    public long getDuration() {
        return duration;
    }

    public Timer getTimer() {
        return timer;
    }

    public float getAnimationProgress() {
        return animationProgress;
    }

    public void setAnimationProgress(float animationProgress) {
        this.animationProgress = animationProgress;
    }

    public boolean isDemo() {
        return demo;
    }

    public void dismiss() {
        this.expired = true;
    }

    // Builder methods
    public static Builder create() {
        return new Builder();
    }

    public static class Builder {
        private final Notification notification;

        private Builder() {
            notification = new Notification();
        }

        public Builder withTitle(String title) {
            notification.title = title;
            return this;
        }

        public Builder withContent(String content) {
            notification.content = content;
            return this;
        }

        public Builder withType(NotificationType type) {
            notification.type = type;
            return this;
        }

        public Builder withDuration(long duration) {
            notification.duration = duration;
            return this;
        }

        public Builder asDemo(boolean demo) {
            notification.demo = demo;
            return this;
        }

        public Notification build() {
            return notification;
        }

        // Convenience methods for common notification types
        public static Notification info(String title, String content, long duration) {
            return create().withTitle(title).withContent(content)
                    .withType(NotificationType.INFO).withDuration(duration).build();
        }

        public static Notification warning(String title, String content, long duration) {
            return create().withTitle(title).withContent(content)
                    .withType(NotificationType.WARNING).withDuration(duration).build();
        }

        public static Notification error(String title, String content, long duration) {
            return create().withTitle(title).withContent(content)
                    .withType(NotificationType.ERROR).withDuration(duration).build();
        }

        public static Notification success(String title, String content, long duration) {
            return create().withTitle(title).withContent(content)
                    .withType(NotificationType.SUCCESS).withDuration(duration).build();
        }
    }
}