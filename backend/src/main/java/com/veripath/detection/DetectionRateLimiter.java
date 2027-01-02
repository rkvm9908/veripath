package com.veripath.detection;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.UUID;

@Component
public class DetectionRateLimiter {

    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_MILLIS =
            Duration.ofMinutes(1).toMillis();

    private final ConcurrentHashMap<UUID, Window> windows =
            new ConcurrentHashMap<>();

    public boolean allow(UUID userId) {

        if (userId == null) {
            return false;
        }

        long now = System.currentTimeMillis();
        AtomicBoolean allowed = new AtomicBoolean(false);

        windows.compute(userId, (key, current) -> {

            if (current == null
                    || now - current.startedAt() >= WINDOW_MILLIS) {

                allowed.set(true);
                return new Window(now, 1);
            }

            if (current.requestCount() >= MAX_REQUESTS) {
                return current;
            }

            allowed.set(true);

            return new Window(
                    current.startedAt(),
                    current.requestCount() + 1
            );
        });

        // Keep the in-memory limiter bounded on a single backend instance.
        if (windows.size() > 10000) {
            windows.entrySet().removeIf(
                    entry -> now - entry.getValue().startedAt()
                            >= WINDOW_MILLIS
            );
        }

        return allowed.get();
    }

    private record Window(
            long startedAt,
            int requestCount
    ) {
    }
}