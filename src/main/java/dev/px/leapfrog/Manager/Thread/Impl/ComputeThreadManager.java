package dev.px.leapfrog.Manager.Thread.Impl;

import dev.px.leapfrog.Util.Thread.LeapfrogThreadFactory;

import java.util.concurrent.*;

public class ComputeThreadManager {
    private final ThreadPoolExecutor computePool;
    private final ConcurrentLinkedQueue<Future<?>> computeTasks;
    private static final int COMPUTE_THREAD_COUNT = Runtime.getRuntime().availableProcessors() - 1;

    public ComputeThreadManager(ThreadGroup parentGroup) {
        this.computeTasks = new ConcurrentLinkedQueue<>();
        this.computePool = new ThreadPoolExecutor(
                COMPUTE_THREAD_COUNT,
                COMPUTE_THREAD_COUNT,
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(),
                new LeapfrogThreadFactory(new ThreadGroup(parentGroup, "Compute"), Thread.NORM_PRIORITY - 1)
        );
    }

    public <T> Future<T> submitComputeTask(Callable<T> task) {
        Future<T> future = computePool.submit(task);
        computeTasks.add(future);
        return future;
    }

    public void shutdown() {
        computeTasks.forEach(future -> future.cancel(true));
        computePool.shutdown();
    }
}