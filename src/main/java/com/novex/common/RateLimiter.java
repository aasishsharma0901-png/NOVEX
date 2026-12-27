package com.novex.common;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Fixed-window counter held in memory. Fine for one server; use Redis for several. */
@Component
public class RateLimiter {

    private record Window(long expiresAt, int count) {}

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public boolean isBlocked(String key, int max) {
        Window w = windows.get(key);
        return w != null && System.currentTimeMillis() < w.expiresAt() && w.count() >= max;
    }

    public void hit(String key, Duration window) {
        long now = System.currentTimeMillis();
        windows.compute(key, (k, w) ->
            (w == null || now >= w.expiresAt())
                ? new Window(now + window.toMillis(), 1)
                : new Window(w.expiresAt(), w.count() + 1));
        if (windows.size() > 10_000) {
            windows.values().removeIf(w -> now >= w.expiresAt());
        }
    }

    public void clear(String key) {
        windows.remove(key);
    }
}