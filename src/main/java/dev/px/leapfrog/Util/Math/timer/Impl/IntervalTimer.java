package dev.px.leapfrog.Util.Math.timer.Impl;

import dev.px.leapfrog.Util.Math.timer.AbstractTimer;

/**
 * Timer that triggers at regular intervals
 */
public class IntervalTimer extends AbstractTimer {
    private final long interval;
    private long lastTriggerTime;

    /**
     * Creates an interval timer with specified interval
     *
     * @param interval Interval in milliseconds
     */
    public IntervalTimer(long interval) {
        super();
        this.interval = interval;
        this.lastTriggerTime = System.nanoTime();
    }

    /**
     * Checks if the interval has elapsed and resets if it has
     *
     * @return True if interval elapsed
     */
    public boolean trigger() {
        long currentTime = System.nanoTime();
        if (convertNanoToMillis(currentTime - lastTriggerTime) >= interval) {
            lastTriggerTime = currentTime;
            return true;
        }
        return false;
    }

    /**
     * Gets time until next trigger in milliseconds
     *
     * @return Time until next trigger
     */
    public long getTimeUntilTrigger() {
        long elapsed = convertNanoToMillis(System.nanoTime() - lastTriggerTime);
        return elapsed >= interval ? 0 : interval - elapsed;
    }

    /**
     * Sets a new interval time
     *
     * @param interval New interval in milliseconds
     */
    public void setInterval(long interval) {
        this.lastTriggerTime = System.nanoTime();
    }

    /**
     * Gets current interval setting
     *
     * @return Current interval in milliseconds
     */
    public long getInterval() {
        return interval;
    }
}
