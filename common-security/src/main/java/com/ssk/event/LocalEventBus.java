package com.ssk.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Minimal in-JVM publish/subscribe bus — a "mini Kafka" for intra-service
 * domain events.
 *
 * <p>Each subscription gets its own bounded {@link BlockingQueue} drained by a
 * dedicated daemon thread, giving per-subscriber ordering and offset tracking
 * ({@link Subscription#delivered()} / {@link Subscription#dropped()}). When a
 * subscriber's queue is full the event is dropped and counted — mirroring a
 * DLQ/backpressure signal rather than blocking the publisher.</p>
 *
 * <p><b>Scope:</b> single JVM only. For cross-service messaging use Kafka —
 * this class exists for decoupling inside one service (e.g. order → async
 * notification) without pulling broker infrastructure into the request path.</p>
 */
public class LocalEventBus {

    private static final Logger log = LoggerFactory.getLogger(LocalEventBus.class);

    private final int queueCapacity;
    private final Map<String, CopyOnWriteArrayList<Subscription<?>>> topics = new ConcurrentHashMap<>();

    public LocalEventBus() {
        this(1024);
    }

    public LocalEventBus(int queueCapacity) {
        this.queueCapacity = queueCapacity;
    }

    /** Handle for an active subscription — tracks delivery/drop offsets. */
    public static final class Subscription<T> {
        private final String topic;
        private final BlockingQueue<T> queue;
        private final AtomicLong delivered = new AtomicLong();
        private final AtomicLong dropped = new AtomicLong();

        private Subscription(String topic, int capacity) {
            this.topic = topic;
            this.queue = new LinkedBlockingQueue<>(capacity);
        }

        public long delivered() { return delivered.get(); }
        public long dropped() { return dropped.get(); }
        public String topic() { return topic; }
    }

    /**
     * Subscribe a handler to a topic. The handler runs on a dedicated daemon
     * thread, so subscribers never block the publisher.
     */
    @SuppressWarnings("unchecked")
    public <T> Subscription<T> subscribe(String topic, Class<T> type, Consumer<T> handler) {
        Subscription<T> sub = new Subscription<>(topic, queueCapacity);
        topics.computeIfAbsent(topic, t -> new CopyOnWriteArrayList<>()).add((Subscription<?>) sub);

        Thread worker = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    T event = sub.queue.take();
                    try {
                        handler.accept(event);
                    } catch (Exception ex) {
                        log.warn("Event handler failed on topic '{}': {}", topic, ex.getMessage());
                    }
                    sub.delivered.incrementAndGet();
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, "eventbus-" + topic + "-" + System.identityHashCode(sub));
        worker.setDaemon(true);
        worker.start();
        return sub;
    }

    /** Publish to all current subscribers; non-blocking, drops counted on overflow. */
    @SuppressWarnings("unchecked")
    public <T> void publish(String topic, T event) {
        CopyOnWriteArrayList<Subscription<?>> subs = topics.get(topic);
        if (subs == null || subs.isEmpty()) {
            return;
        }
        for (Subscription<?> sub : subs) {
            if (!((Subscription<T>) sub).queue.offer(event)) {
                sub.dropped.incrementAndGet();
                log.warn("EventBus topic '{}' queue full — event dropped (dropped={})",
                        topic, sub.dropped.get());
            }
        }
    }

    /** Per-topic subscriber counts and cumulative drop counts (for metrics/tests). */
    public Map<String, long[]> stats() {
        Map<String, long[]> out = new ConcurrentHashMap<>();
        topics.forEach((topic, subs) -> {
            long delivered = 0, dropped = 0;
            for (Subscription<?> s : subs) {
                delivered += s.delivered();
                dropped += s.dropped();
            }
            out.put(topic, new long[]{subs.size(), delivered, dropped});
        });
        return out;
    }
}
