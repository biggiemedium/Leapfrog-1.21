package dev.px.leapfrog.Util.Math.timer.Impl;

import dev.px.leapfrog.Util.Math.timer.AbstractTimer;

/**
 * Simple timer that starts immediately when created
 * and tracks elapsed time since creation
 */
public class StartTimer extends AbstractTimer {

    /**
     * Creates a new start timer that begins counting immediately
     */
    public StartTimer() {
        super();
    }

    /**
     * Gets elapsed time in seconds
     *
     * @return Elapsed time in seconds
     */
    public double getElapsedSeconds() {
        return getElapsedTime() / 1000.0;
    }

    /**
     * Gets elapsed time in minutes
     *
     * @return Elapsed time in minutes
     */
    public double getElapsedMinutes() {
        return getElapsedSeconds() / 60.0;
    }

    /**
     * Checks if timer has been running for at least the specified duration
     *
     * @param seconds Duration in seconds
     * @return True if timer has been running for at least the specified duration
     */
    public boolean hasReached(double seconds) {
        return getElapsedSeconds() >= seconds;
    }

    /**
     * Formats elapsed time as a string (MM:SS.mmm)
     *
     * @return Formatted time string
     */
    public String getFormattedTime() {
        long elapsedMs = getElapsedTime();
        long minutes = (elapsedMs / 60000) % 60;
        long seconds = (elapsedMs / 1000) % 60;
        long milliseconds = elapsedMs % 1000;

        return String.format("%02d:%02d.%03d", minutes, seconds, milliseconds);
    }
}