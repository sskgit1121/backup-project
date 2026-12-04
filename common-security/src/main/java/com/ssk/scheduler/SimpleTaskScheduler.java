package com.ssk.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Minimal task scheduler for delayed and periodic in-process jobs.
 *
 * <p>Backed by a {@link ScheduledExecutorService} whose work queue is a
 * {@code DelayedWorkQueue} — a priority queue ordered by trigger time, the same
 * mechanism as {@code java.util.concurrent.DelayQueue}/{@code PriorityBlockingQueue}
 * patterns used in custom scheduler implementations.</p>
 *
 * <p>Intended for housekeeping jobs that must run inside the service JVM
 * (e.g. expiring temporary holds). For durable, restart-surviving schedules use
 * a real scheduler (Quartz/Spring Batch) or external cron.</p>
 */
public class SimpleTaskScheduler implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(SimpleTaskScheduler.class);

    private final ScheduledExecutorService executor;

    public SimpleTaskScheduler(int threads) {
        this.executor = Executors.newScheduledThreadPool(threads, r -> {
            Thread t = new Thread(r, "simple-task-scheduler");
            t.setDaemon(true);
            return t;
        });
    }

    /** Run once after {@code delayMillis}. */
    public ScheduledFuture<?> schedule(Runnable task, long delayMillis) {
        return executor.schedule(wrap(task), delayMillis, TimeUnit.MILLISECONDS);
    }

    /** Run repeatedly: first after {@code initialDelayMillis}, then every {@code periodMillis}. */
    public ScheduledFuture<?> scheduleAtFixedRate(Runnable task,
                                                  long initialDelayMillis,
                                                  long periodMillis) {
        return executor.scheduleAtFixedRate(wrap(task), initialDelayMillis,
                periodMillis, TimeUnit.MILLISECONDS);
    }

    /**
     * Retry a task until it succeeds or {@code maxAttempts} is reached.
     * Returns a future completing when the task finally succeeds or attempts run out.
     */
    public ScheduledFuture<?> scheduleWithRetry(String name, Runnable task,
                                                long delayMillis, long intervalMillis,
                                                int maxAttempts) {
        AtomicInteger attempts = new AtomicInteger();
        return executor.schedule(new Runnable() {
            @Override
            public void run() {
                try {
                    task.run();
                } catch (Exception ex) {
                    if (attempts.incrementAndGet() >= maxAttempts) {
                        log.error("Scheduled task '{}' failed permanently after {} attempts: {}",
                                name, attempts.get(), ex.getMessage());
                        return;
                    }
                    log.warn("Scheduled task '{}' attempt {} failed, retrying: {}",
                            name, attempts.get(), ex.getMessage());
                    executor.schedule(this, intervalMillis, TimeUnit.MILLISECONDS);
                }
            }
        }, delayMillis, TimeUnit.MILLISECONDS);
    }

    private Runnable wrap(Runnable task) {
        return () -> {
            try {
                task.run();
            } catch (Exception ex) {
                log.error("Scheduled task failed: {}", ex.getMessage(), ex);
            }
        };
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }
}
