package dev.px.leapfrog.Util.Math.timer.Impl;

import dev.px.leapfrog.Util.Math.timer.AbstractTimer;

/**
 * High precision timer for measuring code performance
 */
public class PerformanceTimer extends AbstractTimer {
    private long lapTime;

    /**
     * Creates a new performance timer and starts it
     */
    public PerformanceTimer() {
        super();
        this.lapTime = startTime;
    }

    /**
     * Measures time since last lap and updates lap time
     *
     * @return Time since last lap in milliseconds
     */
    public long lap() {
        long currentTime = System.nanoTime();
        long elapsed = convertNanoToMillis(currentTime - lapTime);
        lapTime = currentTime;
        return elapsed;
    }

    /**
     * Gets current elapsed time with nanosecond precision
     *
     * @return Elapsed time in nanoseconds
     */
    public long getElapsedNanos() {
        return paused ? (pausedAt - startTime) : (System.nanoTime() - startTime);
    }

    /**
     * Gets elapsed time in seconds (floating point for precision)
     *
     * @return Elapsed time in seconds
     */
    public double getElapsedSeconds() {
        return getElapsedNanos() / 1_000_000_000.0;
    }
}
