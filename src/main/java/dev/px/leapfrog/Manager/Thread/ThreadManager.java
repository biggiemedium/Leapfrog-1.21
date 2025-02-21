package dev.px.leapfrog.Manager.Thread;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Thread.Impl.ComputeThreadManager;
import dev.px.leapfrog.Manager.Thread.Impl.NetworkThreadManager;
import dev.px.leapfrog.Util.Thread.LeapfrogThreadFactory;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * @author biggiemedium
 * @created 2025-02-21
 */
public class ThreadManager {

    private final ThreadGroup mainThreadGroup;
    private final ThreadPoolExecutor mainPool;
    private final ScheduledExecutorService scheduledPool;
    private final ConcurrentLinkedQueue<Future<?>> activeTasks;

    private final NetworkThreadManager networkManager;
    private final ComputeThreadManager computeManager;

    private static final int CORE_POOL_SIZE = Runtime.getRuntime().availableProcessors();
    private static final int MAX_POOL_SIZE = CORE_POOL_SIZE * 2;
    private static final long KEEP_ALIVE_TIME = 60L;

    public ThreadManager() {
        this.mainThreadGroup = new ThreadGroup(Leapfrog.NAME + "ThreadGroup");
        this.activeTasks = new ConcurrentLinkedQueue<>();

        this.mainPool = new ThreadPoolExecutor(
                CORE_POOL_SIZE,
                MAX_POOL_SIZE,
                KEEP_ALIVE_TIME,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                new LeapfrogThreadFactory(mainThreadGroup)
        );

        this.scheduledPool = Executors.newScheduledThreadPool(
                CORE_POOL_SIZE,
                new LeapfrogThreadFactory(mainThreadGroup, Thread.NORM_PRIORITY + 2)
        );

        this.networkManager = new NetworkThreadManager(mainThreadGroup);
        this.computeManager = new ComputeThreadManager(mainThreadGroup);
    }

    /**
     * Submits a task for execution
     * @param task The task to execute
     * @return Future representing the task
     */
    public Future<?> submit(@NotNull Runnable task) {
        Future<?> future = mainPool.submit(task);
        activeTasks.add(future);
        return future;
    }

    /**
     * Submits a task with a result
     * @param task The task to execute
     * @return Future representing the task and its result
     */
    public <T> Future<T> submit(@NotNull Callable<T> task) {
        Future<T> future = mainPool.submit(task);
        activeTasks.add(future);
        return future;
    }

    /**
     * Schedules a task for repeated execution
     * @param task The task to execute
     * @param initialDelay Initial delay before first execution
     * @param period Period between executions
     * @param timeUnit Time unit for delay and period
     * @return ScheduledFuture representing the periodic task
     */
    public ScheduledFuture<?> scheduleAtFixedRate(@NotNull Runnable task,
                                                  long initialDelay,
                                                  long period,
                                                  @NotNull TimeUnit timeUnit) {
        return scheduledPool.scheduleAtFixedRate(task, initialDelay, period, timeUnit);
    }

    /**
     * Executes a task asynchronously with a callback
     * @param task The task to execute
     * @param callback Callback to execute when task completes
     */
    public <T> Future<T> submitAsync(@NotNull Callable<T> task, @NotNull Consumer<T> callback) {
        return mainPool.submit(() -> {
            T result = task.call();
            callback.accept(result);
            return result;
        });
    }

    /**
     * Cancels all active tasks
     */
    public void cancelAllTasks() {
        activeTasks.removeIf(future -> {
            future.cancel(true);
            return true;
        });
    }

    /**
     * Shuts down all thread pools and managers
     */
    public void shutdown() {
        cancelAllTasks();
        mainPool.shutdown();
        scheduledPool.shutdown();
        networkManager.shutdown();
        computeManager.shutdown();

        try {
            mainPool.awaitTermination(5, TimeUnit.SECONDS);
            scheduledPool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Leapfrog.LOGGER.error("Error shutting down thread pools", e);
            Thread.currentThread().interrupt();
        }
    }

    public NetworkThreadManager getNetworkManager() { return networkManager; }
    public ComputeThreadManager getComputeManager() { return computeManager; }
}