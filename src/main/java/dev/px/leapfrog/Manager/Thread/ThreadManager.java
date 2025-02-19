package dev.px.leapfrog.Manager.Thread;

import dev.px.leapfrog.Leapfrog;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;

public class ThreadManager extends LinkedBlockingQueue<Runnable> {

    private final ThreadGroup threadGroup = new ThreadGroup(Leapfrog.NAME + "ThreadGroup");

    public ThreadManager() {
        super();
    }

    /**
     * Adds a new task to the queue and starts a thread to handle it.
     *
     * @param task The task to execute.
     */
    public void addTask(Runnable task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }
        this.add(task);
        executeTask(task);
    }

    /**
     * Executes a task by creating a new thread.
     *
     * @param task The task to execute.
     */
    private void executeTask(Runnable task) {
        Thread thread = new Thread(threadGroup, task, Leapfrog.NAME + System.nanoTime());
        thread.setDaemon(true); // Daemon threads to prevent blocking the application from exiting.
        thread.start();
    }

    /**
     * Cancels a task if it is still in the queue.
     *
     * @param task The task to cancel.
     * @return True if the task was in the queue and removed, false otherwise.
     */
    public boolean cancelTask(Runnable task) {
        return this.remove(task);
    }

    /**
     * Checks if a specific task is still in the queue.
     *
     * @param task The task to check.
     * @return True if the task is in the queue, false otherwise.
     */
    public boolean isTaskQueued(Runnable task) {
        return this.contains(task);
    }

    /**
     * Shuts down all threads in the thread group.
     */
    public void shutdownAll() {
        this.threadGroup.interrupt();
        this.clear();
    }

    /**
     * Returns the number of currently active threads in the group.
     *
     * @return The number of active threads.
     */
    public int getActiveThreadCount() {
        return threadGroup.activeCount();
    }

}
