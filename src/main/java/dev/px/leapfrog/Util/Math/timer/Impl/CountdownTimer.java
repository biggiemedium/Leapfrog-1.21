package dev.px.leapfrog.Util.Math.timer.Impl;

import dev.px.leapfrog.Util.Math.timer.AbstractTimer;

/**
 * Timer that counts down from a specified duration
 */
public class CountdownTimer extends AbstractTimer {
    private final long duration;

    /**
     * Creates a countdown timer with specified duration
     *
     * @param milliseconds Duration in milliseconds
     */
    public CountdownTimer(long milliseconds) {
        super();
        this.duration = milliseconds;
    }

    /**
     * Checks if the countdown has completed
     *
     * @return True if countdown is finished
     */
    public boolean finished() {
        return getElapsedTime() >= duration;
    }

    /**
     * Gets remaining time in milliseconds
     *
     * @return Remaining time (0 if finished)
     */
    public long getRemaining() {
        return Math.max(0, duration - getElapsedTime());
    }

    /**
     * Gets completion percentage (0-100)
     *
     * @return Completion percentage
     */
    public float getPercentage() {
        return Math.min(100, (getElapsedTime() * 100f) / duration);
    }
}
