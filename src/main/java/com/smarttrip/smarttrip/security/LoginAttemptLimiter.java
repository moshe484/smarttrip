package com.smarttrip.smarttrip.security;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/** Local, thread-safe sliding-window admission control. No passwords are stored. */
public final class LoginAttemptLimiter {
    private final long window;
    private final int perAddressLimit;
    private final int globalLimit;
    private final LongSupplier clock;
    private final ArrayDeque<Long> global = new ArrayDeque<>();
    private final Map<String, ArrayDeque<Long>> addresses = new HashMap<>();

    public LoginAttemptLimiter() {
        this(Duration.ofMinutes(1), 10, 300, System::nanoTime);
    }

    LoginAttemptLimiter(Duration duration, int perAddressLimit, int globalLimit,
                        LongSupplier clock) {
        this.window = duration.toNanos();
        this.perAddressLimit = perAddressLimit;
        this.globalLimit = globalLimit;
        this.clock = clock;
    }

    /** Returns zero if admitted; otherwise seconds until retry. */
    public synchronized long retryAfter(String address) {
        long now = clock.getAsLong();
        prune(global, now);
        addresses.values().removeIf(queue -> {
            prune(queue, now);
            return queue.isEmpty();
        });
        var local = addresses.get(address);
        long wait = 0;
        if (global.size() >= globalLimit) {
            wait = window - (now - global.getFirst());
        }
        if (local != null && local.size() >= perAddressLimit) {
            wait = Math.max(wait, window - (now - local.getFirst()));
        }
        if (wait > 0) return Math.max(1, (wait + 999_999_999L) / 1_000_000_000L);
        addresses.computeIfAbsent(address, key -> new ArrayDeque<>()).addLast(now);
        global.addLast(now);
        return 0;
    }

    private void prune(ArrayDeque<Long> queue, long now) {
        while (!queue.isEmpty() && now - queue.getFirst() >= window) {
            queue.removeFirst();
        }
    }
}
