package dev.px.leapfrog.Manager.Game;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Deque;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Manages TPS (Ticks Per Second) tracking and client tick synchronization with priority-based adjustments.
 */
public class TPSManager {
    private static final int MAX_SAMPLES = 20;
    private static final float DEFAULT_TICK_RATE = 1.0f;

    private final Deque<Float> ticks = new ConcurrentLinkedDeque<>();
    private final Map<String, TickAdjustment> activeAdjustments = new ConcurrentHashMap<>();
    private long lastUpdateTime;
    private volatile float currentClientTick = DEFAULT_TICK_RATE;

    public TPSManager() {
        this.lastUpdateTime = System.currentTimeMillis();
    }

    /**
     * Represents a tick rate adjustment with priority and source information
     */
    public static class TickAdjustment {
        private final String source;
        private final float tickRate;
        private final Priority priority;
        private final long timestamp;

        private TickAdjustment(String source, float tickRate, Priority priority) {
            this.source = source;
            this.tickRate = tickRate;
            this.priority = priority;
            this.timestamp = System.currentTimeMillis();
        }

        public String getSource() { return source; }
        public float getTickRate() { return tickRate; }
        public Priority getPriority() { return priority; }
        public long getTimestamp() { return timestamp; }
    }

    /**
     * Priority levels for tick adjustments
     */
    public enum Priority {
        LOW(1),        // Elytra, aesthetic modules
        MEDIUM(2),     // Flight, movement assists
        HIGH(3),       // Speed, critical movement modules
        CRITICAL(4);   // Emergency overrides, admin controls

        private final int level;

        Priority(int level) {
            this.level = level;
        }

        public int getLevel() { return level; }
    }

    /**
     * Builder for creating tick adjustments with fluent API
     */
    public static class TickAdjustmentBuilder {
        private final TPSManager manager;
        private String source;
        private float tickRate = DEFAULT_TICK_RATE;
        private Priority priority = Priority.MEDIUM;

        private TickAdjustmentBuilder(TPSManager manager) {
            this.manager = manager;
        }

        public TickAdjustmentBuilder from(String source) {
            this.source = source;
            return this;
        }

        public TickAdjustmentBuilder rate(float tickRate) {
            this.tickRate = Math.max(0.1f, Math.min(10.0f, tickRate)); // Clamp between 0.1x and 10x
            return this;
        }

        public TickAdjustmentBuilder priority(Priority priority) {
            this.priority = priority;
            return this;
        }

        public TickAdjustmentBuilder lowPriority() {
            return priority(Priority.LOW);
        }

        public TickAdjustmentBuilder mediumPriority() {
            return priority(Priority.MEDIUM);
        }

        public TickAdjustmentBuilder highPriority() {
            return priority(Priority.HIGH);
        }

        public TickAdjustmentBuilder criticalPriority() {
            return priority(Priority.CRITICAL);
        }

        public void apply() {
            if (source == null || source.isEmpty()) {
                throw new IllegalArgumentException("Source must be specified");
            }
            manager.setTickAdjustment(source, tickRate, priority);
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
     * Create a new tick adjustment builder
     */
    public TickAdjustmentBuilder adjustTick() {
        return new TickAdjustmentBuilder(this);
    }

    /**
     * Set a tick adjustment with priority handling
     */
    private void setTickAdjustment(String source, float tickRate, Priority priority) {
        TickAdjustment adjustment = new TickAdjustment(source, tickRate, priority);
        activeAdjustments.put(source, adjustment);
        recalculateClientTick();
    }

    /**
     * Remove a tick adjustment by source
     */
    public void removeTickAdjustment(String source) {
        if (activeAdjustments.remove(source) != null) {
            recalculateClientTick();
        }
    }

    /**
     * Clear all tick adjustments and reset to default
     */
    public void clearAllAdjustments() {
        activeAdjustments.clear();
        currentClientTick = DEFAULT_TICK_RATE;
    }

    /**
     * Get information about active adjustments
     */
    public Map<String, TickAdjustment> getActiveAdjustments() {
        return new ConcurrentHashMap<>(activeAdjustments);
    }

    /**
     * Get the currently active adjustment (highest priority)
     */
    public TickAdjustment getActiveAdjustment() {
        return activeAdjustments.values().stream()
                .max((a, b) -> {
                    int priorityCompare = Integer.compare(a.getPriority().getLevel(), b.getPriority().getLevel());
                    if (priorityCompare == 0) {
                        // If same priority, prefer more recent
                        return Long.compare(a.getTimestamp(), b.getTimestamp());
                    }
                    return priorityCompare;
                })
                .orElse(null);
    }

    /**
     * Recalculate the effective client tick rate based on priorities
     */
    private void recalculateClientTick() {
        TickAdjustment activeAdjustment = getActiveAdjustment();
        currentClientTick = activeAdjustment != null ? activeAdjustment.getTickRate() : DEFAULT_TICK_RATE;
    }

    /**
     * Process a world time update packet to calculate and record the current TPS
     */
    public void onWorldTimeUpdate() {
        long currentTime = System.currentTimeMillis();
        float tps = 20000.0f / (currentTime - lastUpdateTime);

        ticks.addFirst(tps);

        while (ticks.size() > MAX_SAMPLES) {
            ticks.removeLast();
        }

        lastUpdateTime = currentTime;
    }

    /**
     * Get the current client tick rate
     */
    public float getClientTick() {
        return currentClientTick;
    }

    /**
     * Get the adjusted tick rate (alias for consistency)
     */
    public float getAdjustedTickRate() {
        return currentClientTick;
    }

    /**
     * Get all TPS samples
     */
    public Deque<Float> getTicks() {
        return new ConcurrentLinkedDeque<>(ticks);
    }

    /**
     * Calculate the average TPS from all samples
     */
    public float getTpsAverage() {
        try {
            ArrayList<Float> ticksCopy = new ArrayList<>(ticks);
            if (ticksCopy.isEmpty()) {
                return 20.0f;
            }

            float sum = ticksCopy.stream()
                    .reduce(0.0f, Float::sum);
            return Math.min(20.0f, sum / ticksCopy.size());
        } catch (ConcurrentModificationException e) {
            return 20.0f;
        }
    }

    /**
     * Get the most recent TPS value
     */
    public float getTpsCurrent() {
        try {
            return ticks.isEmpty() ? 20.0f : ticks.getFirst();
        } catch (NoSuchElementException e) {
            return 20.0f;
        }
    }

    /**
     * Find the minimum TPS from all samples
     */
    public float getTpsMin() {
        try {
            return ticks.stream()
                    .min(Float::compareTo)
                    .orElse(20.0f);
        } catch (ConcurrentModificationException e) {
            return 20.0f;
        }
    }

    /**
     * Get TPS based on the specified synchronization mode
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
     * Reset the TPS tracking but preserve tick adjustments
     */
    public void reset() {
        ticks.clear();
        lastUpdateTime = System.currentTimeMillis();
    }

    /**
     * Reset everything including tick adjustments
     */
    public void fullReset() {
        reset();
        clearAllAdjustments();
    }
}