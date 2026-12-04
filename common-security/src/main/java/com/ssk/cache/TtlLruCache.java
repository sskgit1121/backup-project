package com.ssk.cache;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Fixed-size LRU cache with per-entry TTL and striped fine-grained locking.
 *
 * <p>Entries are partitioned across {@value #STRIPES} independent segments, each
 * guarded by its own {@link ReentrantLock} and access-ordered
 * {@link LinkedHashMap}. This gives near-{@code ConcurrentHashMap} concurrency
 * for reads/writes on different keys while still providing LRU eviction and
 * TTL expiry — the standard two-level (L1) cache primitive. Pair with a shared
 * L2 (e.g. Redis) for multi-instance deployments.</p>
 *
 * <p>Not a Spring bean by default — instantiate where needed so cache policy
 * (size, TTL) stays explicit at the call site.</p>
 */
public class TtlLruCache<K, V> {

    private static final int STRIPES = 16;

    private final long ttlNanos;
    private final int maxSizePerStripe;
    private final ReentrantLock[] locks;
    private final LinkedHashMap<K, Entry<V>>[] stripes;

    private static final class Entry<V> {
        final V value;
        final long expireAtNanos;

        Entry(V value, long expireAtNanos) {
            this.value = value;
            this.expireAtNanos = expireAtNanos;
        }

        boolean expired() {
            return System.nanoTime() - expireAtNanos >= 0;
        }
    }

    @SuppressWarnings("unchecked")
    public TtlLruCache(int maxSize, long ttl, TimeUnit unit) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be positive");
        }
        this.ttlNanos = unit.toNanos(ttl);
        this.maxSizePerStripe = Math.max(1, (maxSize + STRIPES - 1) / STRIPES);
        this.locks = new ReentrantLock[STRIPES];
        this.stripes = new LinkedHashMap[STRIPES];
        for (int i = 0; i < STRIPES; i++) {
            locks[i] = new ReentrantLock();
            stripes[i] = new LinkedHashMap<K, Entry<V>>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<K, Entry<V>> eldest) {
                    return size() > maxSizePerStripe;
                }
            };
        }
    }

    private int stripeFor(K key) {
        return (key.hashCode() & Integer.MAX_VALUE) % STRIPES;
    }

    public V get(K key) {
        int s = stripeFor(key);
        locks[s].lock();
        try {
            Entry<V> e = stripes[s].get(key);
            if (e == null) {
                return null;
            }
            if (e.expired()) {
                stripes[s].remove(key);
                return null;
            }
            return e.value;
        } finally {
            locks[s].unlock();
        }
    }

    public void put(K key, V value) {
        int s = stripeFor(key);
        locks[s].lock();
        try {
            stripes[s].put(key, new Entry<>(value, System.nanoTime() + ttlNanos));
        } finally {
            locks[s].unlock();
        }
    }

    public void invalidate(K key) {
        int s = stripeFor(key);
        locks[s].lock();
        try {
            stripes[s].remove(key);
        } finally {
            locks[s].unlock();
        }
    }

    public void clear() {
        for (int i = 0; i < STRIPES; i++) {
            locks[i].lock();
            try {
                stripes[i].clear();
            } finally {
                locks[i].unlock();
            }
        }
    }

    /** Approximate total size across all stripes (for metrics/tests). */
    public int size() {
        int total = 0;
        for (int i = 0; i < STRIPES; i++) {
            locks[i].lock();
            try {
                total += stripes[i].size();
            } finally {
                locks[i].unlock();
            }
        }
        return total;
    }
}
