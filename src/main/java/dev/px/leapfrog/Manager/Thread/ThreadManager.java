package dev.px.leapfrog.Manager.Thread;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Util.Thread.LeapfrogThreadFactory;
import net.minecraft.client.MinecraftClient;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Thread manager that allows executing tasks on either custom thread pools or the game thread.
 * Uses a builder pattern for task execution configuration.
 *
 * @author PX
 * @created 2025-04-08
 */
public class ThreadManager {

    private final ThreadGroup mainThreadGroup;
    private final ThreadPoolExecutor mainPool;
    private final ScheduledExecutorService scheduledPool;
    private final ConcurrentLinkedQueue<Future<?>> activeTasks;

    private static final int CORE_POOL_SIZE = Runtime.getRuntime().availableProcessors();
    private static final int MAX_POOL_SIZE = CORE_POOL_SIZE * 2;
    private static final int SCHEDULED_POOL_SIZE = CORE_POOL_SIZE;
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
                SCHEDULED_POOL_SIZE,
                new LeapfrogThreadFactory(mainThreadGroup, Thread.NORM_PRIORITY + 2)
        );
    }

    /**
     * Creates a task builder for executing code in various thread contexts
     * @return A new TaskBuilder instance
     */
    public TaskBuilder task() {
        return new TaskBuilder();
    }

    /**
     * Submits a task for execution on the main thread pool
     * @param task The task to execute
     * @return Future representing the task
     */
    public Future<?> submit(@NotNull Runnable task) {
        Future<?> future = mainPool.submit(task);
        activeTasks.add(future);
        return future;
    }

    /**
     * Submits a task with a result to the main thread pool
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
     * Cancels all active tasks
     */
    public synchronized void cancelAllTasks() {
        activeTasks.removeIf(future -> {
            future.cancel(true);
            return true;
        });
    }

    /**
     * Shuts down all thread pools
     */
    public void shutdown() {
        cancelAllTasks();
        mainPool.shutdown();
        scheduledPool.shutdown();

        try {
            mainPool.awaitTermination(5, TimeUnit.SECONDS);
            scheduledPool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Leapfrog.LOGGER.error("Error shutting down thread pools", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Builder for configuring and executing tasks in different threading contexts
     */
    public class TaskBuilder {
        private ExecutionContext executionContext = ExecutionContext.CUSTOM;
        private TaskType taskType = TaskType.COMPUTE;

        /**
         * Sets the execution context to the game thread
         * @return This builder for chaining
         */
        public TaskBuilder onGameThread() {
            this.executionContext = ExecutionContext.GAME;
            return this;
        }

        /**
         * Sets the execution context to a custom thread from the thread pool
         * @return This builder for chaining
         */
        public TaskBuilder onCustomThread() {
            this.executionContext = ExecutionContext.CUSTOM;
            return this;
        }

        /**
         * Sets the task type to network operations
         * @return This builder for chaining
         */
        public TaskBuilder asNetwork() {
            this.taskType = TaskType.NETWORK;
            return this;
        }

        /**
         * Sets the task type to computation operations
         * @return This builder for chaining
         */
        public TaskBuilder asCompute() {
            this.taskType = TaskType.COMPUTE;
            return this;
        }

        /**
         * Executes a runnable task
         * @param runnable The task to execute
         * @return Future representing task completion
         */
        public Future<?> execute(@NotNull Runnable runnable) {
            return executeTask(() -> {
                runnable.run();
                return null;
            });
        }

        /**
         * Executes a task that returns a result
         * @param callable The task to execute
         * @return Future representing the task and its result
         */
        public <T> Future<T> execute(@NotNull Callable<T> callable) {
            return executeTask(callable);
        }

        /**
         * Executes a supplier that returns a result
         * @param supplier The supplier to execute
         * @return Future representing the task and its result
         */
        public <T> Future<T> supply(@NotNull Supplier<T> supplier) {
            return executeTask(() -> supplier.get());
        }

        /**
         * Creates a pipeline that executes a series of operations in different thread contexts
         * @param gameThreadSupplier Supplier that runs on the game thread
         * @param processor Function that processes the result on a custom thread
         * @param callback Consumer that receives the final result on the game thread
         * @return Future representing the entire pipeline
         */
        public <T, R> CompletableFuture<R> pipeline(
                @NotNull Supplier<T> gameThreadSupplier,
                @NotNull Function<T, R> processor,
                @NotNull Consumer<R> callback) {

            CompletableFuture<T> stage1 = CompletableFuture.supplyAsync(
                    gameThreadSupplier,
                    getExecutor(ExecutionContext.GAME)
            );

            CompletableFuture<R> stage2 = stage1.thenApplyAsync(
                    processor,
                    getExecutor(ExecutionContext.CUSTOM)
            );

            return stage2.thenApplyAsync(result -> {
                callback.accept(result);
                return result;
            }, getExecutor(ExecutionContext.GAME));
        }

        /**
         * Executes a task with the configured execution context and task type
         */
        private <T> Future<T> executeTask(Callable<T> callable) {
            Executor executor = getExecutor(executionContext);

            if (executor == mainPool) {
                // For our thread pools, use the mainPool's submit to track the task
                Future<T> future = mainPool.submit(applyPriorityForTaskType(callable));
                activeTasks.add(future);
                return future;
            } else {
                // For game thread execution, use CompletableFuture
                return CompletableFuture.supplyAsync(() -> {
                    try {
                        return callable.call();
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                }, executor);
            }
        }

        /**
         * Gets the appropriate executor for the execution context
         */
        private Executor getExecutor(ExecutionContext context) {
            if (context == ExecutionContext.GAME) {
                return MinecraftClient.getInstance();
            } else {
                return mainPool;
            }
        }

        /**
         * Wraps the callable with appropriate thread priority based on task type
         */
        private <T> Callable<T> applyPriorityForTaskType(Callable<T> callable) {
            return () -> {
                Thread currentThread = Thread.currentThread();
                int originalPriority = currentThread.getPriority();

                try {
                    if (taskType == TaskType.NETWORK) {
                        // Network tasks get higher priority
                        currentThread.setPriority(Thread.NORM_PRIORITY + 1);
                    }

                    return callable.call();
                } finally {
                    // Restore original priority
                    currentThread.setPriority(originalPriority);
                }
            };
        }
    }

    /**
     * Execution context for tasks
     */
    private enum ExecutionContext {
        GAME,   // Execute on the Minecraft game thread
        CUSTOM  // Execute on our custom thread pool
    }

    /**
     * Type of task for priority handling
     */
    private enum TaskType {
        NETWORK, // Network operations
        COMPUTE  // Computation operations
    }
}