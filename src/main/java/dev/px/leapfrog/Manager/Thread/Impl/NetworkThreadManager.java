package dev.px.leapfrog.Manager.Thread.Impl;

import dev.px.leapfrog.Util.Thread.LeapfrogThreadFactory;

import java.util.concurrent.*;

public class NetworkThreadManager {
    private final ThreadPoolExecutor networkPool;
    private final ConcurrentHashMap<String, Future<?>> activeConnections;
    private static final int NETWORK_THREAD_COUNT = 4;

    public NetworkThreadManager(ThreadGroup parentGroup) {
        this.activeConnections = new ConcurrentHashMap<>();
        this.networkPool = new ThreadPoolExecutor(
                NETWORK_THREAD_COUNT,
                NETWORK_THREAD_COUNT * 2,
                60L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                new LeapfrogThreadFactory(new ThreadGroup(parentGroup, "Network"))
        );
    }

    public Future<?> submitNetworkTask(String connectionId, Callable<?> task) {
        Future<?> future = networkPool.submit(task);
        activeConnections.put(connectionId, future);
        return future;
    }

    public void cancelConnection(String connectionId) {
        Future<?> future = activeConnections.remove(connectionId);
        if (future != null) {
            future.cancel(true);
        }
    }

    public void shutdown() {
        activeConnections.forEach((id, future) -> future.cancel(true));
        networkPool.shutdown();
    }
}