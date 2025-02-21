package dev.px.leapfrog.Util.Thread;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class LeapfrogThreadFactory implements ThreadFactory {
    private final ThreadGroup group;
    private final AtomicInteger threadCount = new AtomicInteger(1);
    private final String namePrefix;
    private final int priority;

    public LeapfrogThreadFactory(ThreadGroup group) {
        this(group, Thread.NORM_PRIORITY);
    }

    public LeapfrogThreadFactory(ThreadGroup group, int priority) {
        this.group = group;
        this.namePrefix = group.getName() + "-Thread-";
        this.priority = priority;
    }

    @Override
    public Thread newThread(Runnable r) {
        Thread thread = new Thread(group, r, namePrefix + threadCount.getAndIncrement());
        thread.setDaemon(true);
        thread.setPriority(priority);
        return thread;
    }
}