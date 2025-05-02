package dev.px.leapfrog.Util.Math.timer;

public class AbstractTimer {

    protected long startTime;
    protected long pausedAt;
    protected boolean paused;

    /**
     * Creates a new timer that starts immediately
     */
    public AbstractTimer() {
        this.reset();
    }

    /**
     * Checks if the specified time has passed since last reset
     *
     * @param ms Time in milliseconds
     * @return True if time has passed
     */
    public boolean passed(long ms) {
        return getElapsedTime() >= ms;
    }

    /**
     * Checks if the specified time has passed since last reset
     *
     * @param ms Time in milliseconds (double precision)
     * @return True if time has passed
     */
    public boolean passed(double ms) {
        return getElapsedTime() >= ms;
    }

    /**
     * Resets the timer to the current time
     */
    public void reset() {
        this.startTime = System.nanoTime();
        this.paused = false;
    }

    /**
     * Returns elapsed time in milliseconds
     *
     * @return Elapsed time
     */
    public long getElapsedTime() {
        return paused
                ? convertNanoToMillis(pausedAt - startTime)
                : convertNanoToMillis(System.nanoTime() - startTime);
    }

    /**
     * Gets remaining time before reaching specified threshold
     *
     * @param threshold Time threshold in milliseconds
     * @return Remaining time in milliseconds (0 if passed)
     */
    public long getRemaining(long threshold) {
        long elapsed = getElapsedTime();
        return elapsed >= threshold ? 0 : threshold - elapsed;
    }

    /**
     * Converts nanoseconds to milliseconds
     *
     * @param nanoTime Time in nanoseconds
     * @return Time in milliseconds
     */
    protected long convertNanoToMillis(long nanoTime) {
        return nanoTime / 1_000_000L;
    }

    /**
     * Pauses the timer
     */
    public void pause() {
        if (!paused) {
            pausedAt = System.nanoTime();
            paused = true;
        }
    }

    /**
     * Resumes the timer if paused
     */
    public void resume() {
        if (paused) {
            startTime += (System.nanoTime() - pausedAt);
            paused = false;
        }
    }

    /**
     * Checks if the timer is currently paused
     *
     * @return True if timer is paused
     */
    public boolean isPaused() {
        return paused;
    }

}
