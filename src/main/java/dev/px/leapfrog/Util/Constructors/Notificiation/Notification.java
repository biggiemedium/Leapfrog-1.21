package dev.px.leapfrog. Util. Constructors. Notificiation;

import dev.px.leapfrog. Util.Render.Animation. Animation;
import dev.px.leapfrog.Util. Render.Animation.Easing;

/**
 * Abstract base class for all notification types
 * Handles common notification behavior like timing, positioning, and animations
 */
public abstract class Notification {
    protected String title;
    protected String text;
    protected long creationTime;
    protected long duration; // in milliseconds

    // Position fields
    protected float currentX;
    protected float currentY;
    protected float targetX;
    protected float targetY;

    // Previous positions for smooth transitions
    protected float previousX;
    protected float previousY;

    // Initial off-screen positions
    public float initialX;
    public float initialY;

    // Slide animation - smoother and faster
    protected Animation slideAnimation;

    // Track if this is the first position update
    private boolean firstPositionSet = false;

    public Notification(String title, String text, long duration) {
        this.title = title;
        this.text = text;
        this.duration = duration;
        this.creationTime = System.currentTimeMillis();

        // Initialize slide animation with smoother easing
        this.slideAnimation = new Animation(350f, false, Easing. CUBIC_OUT);

        // Set initial position off-screen based on type
        initializeOffscreenPosition();

        // Initialize previous positions
        this.previousX = this.initialX;
        this.previousY = this.initialY;
    }

    /**
     * Initialize the starting position for the notification (off-screen)
     * Implemented by child classes to define their entry animation
     */
    protected abstract void initializeOffscreenPosition();

    /**
     * Get the notification type
     * @return The type of this notification
     */
    public abstract NotificationType getType();

    /**
     * Whether this notification should use slide animations
     * @return true if sliding is enabled
     */
    protected abstract boolean shouldSlide();

    public void tick() {
        // Handle any per-tick logic here
    }

    public void updatePosition() {
        if (shouldSlide()) {
            // For the first position set, animate from initialX/Y (off-screen)
            // For subsequent updates, animate from previousX/Y (last position)
            float startX = firstPositionSet ? previousX : initialX;
            float startY = firstPositionSet ?  previousY : initialY;

            currentX = (float) slideAnimation.getCurrent(startX, targetX);
            currentY = (float) slideAnimation.getCurrent(startY, targetY);
        } else {
            currentX = targetX;
            currentY = targetY;
        }
    }

    public boolean isExpired() {
        if (duration <= 0) {
            return false; // Persistent notification
        }
        return System.currentTimeMillis() - creationTime > duration;
    }

    public float getDisplayProgress() {
        // Returns 0.0 to 1.0 for fade-out animations
        if (duration <= 0) return 1.0f;

        long elapsed = System.currentTimeMillis() - creationTime;
        long fadeOutStart = duration - 500; // Start fading 500ms before expiry

        if (elapsed < fadeOutStart) {
            return 1.0f;
        }

        return 1.0f - ((float)(elapsed - fadeOutStart) / 500f);
    }

    // Getters and setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public float getCurrentX() {
        return currentX;
    }

    public float getCurrentY() {
        return currentY;
    }

    public void setTargetPosition(float x, float y) {
        // Only animate position changes if we've already done the initial slide-in
        if (firstPositionSet && shouldSlide()) {
            // Store current position as the start point for the new animation
            this.previousX = this.currentX;
            this. previousY = this.currentY;

            // Set new target
            this.targetX = x;
            this.targetY = y;

            // Restart animation smoothly from current position
            slideAnimation.setState(true);
        } else {
            // First time setting position - animate from off-screen
            this. targetX = x;
            this.targetY = y;

            if (! firstPositionSet && shouldSlide()) {
                slideAnimation.setState(true);
                firstPositionSet = true;
            }
        }
    }

    public float getTargetX() {
        return targetX;
    }

    public float getTargetY() {
        return targetY;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public long getCreationTime() {
        return creationTime;
    }

    public Animation getSlideAnimation() {
        return slideAnimation;
    }

    public enum NotificationType {
        DROPDOWN,
        SIDE,
        SYSTEM_TRAY
    }
}