package dev.px.leapfrog.Manager.Game;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Deque;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Manages TPS (Ticks Per Second) tracking and client tick synchronization.
 * Based on the Shoreline client implementation but with improved thread safety
 * using ConcurrentLinkedDeque instead of EvictingQueue.
 */
public class TickManager {
    /**
     * Maximum number of TPS samples to store
     */
    private static final int MAX_SAMPLES = 20;

    /**
     * Stores TPS samples, limited to MAX_SAMPLES entries
     * Using ConcurrentLinkedDeque for better thread safety than EvictingQueue
     */
    private final Deque<Float> ticks = new ConcurrentLinkedDeque<>();

    /**
     * Timestamp of the last TPS update
     */
    private long lastUpdateTime;

    /**
     * Client tick rate multiplier (default is 1.0f for normal speed)
     */
    private float clientTick = 1.0f;

    /**
     * Initialize the TickManager
     */
    public TickManager() {
        // Initialize with the current time
        this.lastUpdateTime = System.currentTimeMillis();
    }

    /**
     * Process a world time update packet to calculate and record the current TPS
     */
    public void onWorldTimeUpdate() {
        long currentTime = System.currentTimeMillis();
        float tps = 20000.0f / (currentTime - lastUpdateTime);

        // Add the new TPS sample
        ticks.addFirst(tps);

        // Ensure we don't exceed MAX_SAMPLES
        while (ticks.size() > MAX_SAMPLES) {
            ticks.removeLast();
        }

        // Update the timestamp for the next calculation
        lastUpdateTime = currentTime;
    }

    /**
     * Set the client tick rate
     * @param tickRate The new tick rate (1.0f is normal speed)
     */
    public void setClientTick(float tickRate) {
        this.clientTick = tickRate;
    }

    /**
     * Get the current client tick rate
     * @return The current client tick rate
     */
    public float getClientTick() {
        return clientTick;
    }

    /**
     * Apply client tick rate to an event
     * @return The adjusted tick rate to apply to game timing
     */
    public float getAdjustedTickRate() {
        return clientTick;
    }

    /**
     * Get all TPS samples
     * @return A deque containing all TPS samples
     */
    public Deque<Float> getTicks() {
        return ticks;
    }

    /**
     * Calculate the average TPS from all samples
     * @return The average TPS, capped at 20.0f
     */
    public float getTpsAverage() {
        try {
            // Create a copy to avoid concurrent modification issues
            ArrayList<Float> ticksCopy = new ArrayList<>(ticks);
            if (ticksCopy.isEmpty()) {
                return 20.0f;
            }

            float sum = 0.0f;
            for (float t : ticksCopy) {
                sum += t;
            }
            return Math.min(20.0f, sum / ticksCopy.size());
        } catch (ConcurrentModificationException e) {
            // Fallback if copy fails
            return 20.0f;
        }
    }

    /**
     * Get the most recent TPS value
     * @return The current TPS, defaults to 20.0f if no samples are available
     */
    public float getTpsCurrent() {
        try {
            if (!ticks.isEmpty()) {
                return ticks.getFirst();
            }
        } catch (NoSuchElementException ignored) {
            // Handle empty queue
        }
        return 20.0f;
    }

    /**
     * Find the minimum TPS from all samples
     * @return The minimum TPS value, defaults to 20.0f if no samples are available
     */
    public float getTpsMin() {
        try {
            float min = 20.0f;
            for (float t : ticks) {
                min = Math.min(min, t);
            }
            return min;
        } catch (ConcurrentModificationException e) {
            // Fallback if iteration fails
            return 20.0f;
        }
    }

    /**
     * TPS synchronization modes
     */
    public enum TickSync {
        AVERAGE,
        CURRENT,
        MINIMAL,
        NONE
    }

    /**
     * Get TPS based on the specified synchronization mode
     * @param syncMode The TPS synchronization mode
     * @return The TPS value for the specified mode
     */
    public float getTickSync(TickSync syncMode) {
        return switch (syncMode) {
            case AVERAGE -> getTpsAverage();
            case CURRENT -> getTpsCurrent();
            case MINIMAL -> getTpsMin();
            case NONE -> 20.0f;
        };
    }

    /**
     * Reset the TPS tracking
     */
    public void reset() {
        ticks.clear();
        lastUpdateTime = System.currentTimeMillis();
    }
}