package com.tradeflow.security;

import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/** Bounded, thread-safe, process-local fixed-window request budget. */
public final class RequestBudget {
    private final int capacity;
    private final long windowNanos;
    private final LongSupplier clock;
    private final Map<String, Bucket> buckets = new HashMap<>();
    private long windowStart;

    public RequestBudget(int capacity, long windowNanos, LongSupplier clock) {
        if (capacity < 1 || windowNanos < 1) {
            throw new IllegalArgumentException("Invalid request budget");
        }
        this.capacity = capacity;
        this.windowNanos = windowNanos;
        this.clock = clock;
        this.windowStart = clock.getAsLong();
    }

    public synchronized boolean allow(String key, int limit) {
        long now = clock.getAsLong();
        if (now - windowStart >= windowNanos) {
            buckets.clear();
            windowStart = now;
        }
        Bucket bucket = buckets.get(key);
        if (bucket == null) {
            // Fail closed until the next window rather than evict active limits.
            if (buckets.size() >= capacity) {
                return false;
            }
            bucket = new Bucket();
            buckets.put(key, bucket);
        }
        if (bucket.count >= limit) {
            return false;
        }
        bucket.count++;
        return true;
    }

    private static final class Bucket {
        private int count;
    }
}
