package com.finankal.api.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Per-user fixed-window limits: requests per minute, and statement imports per hour. */
// shortcut: limits are per Spring instance; move them to Redis when there is more than one
public class RateLimiter {

    private static class Window {
        Instant start;
        int count;
    }

    private final int requestsPerMinute;
    private final int importsPerHour;
    private final Clock clock;
    // shortcut: entries never evicted, grows by one per user seen; prune or use Caffeine when users reach thousands
    // Window fields are plain (not atomic): they rely on retryAfterSeconds being synchronized.
    private final Map<UUID, Window> minutes = new ConcurrentHashMap<>();
    private final Map<UUID, Window> hours = new ConcurrentHashMap<>();

    public RateLimiter(int requestsPerMinute, int importsPerHour, Clock clock) {
        this.requestsPerMinute = requestsPerMinute;
        this.importsPerHour = importsPerHour;
        this.clock = clock;
    }

    /** 0 when allowed (and counted); otherwise seconds until the window resets (not counted). */
    public synchronized long retryAfterSeconds(UUID userId, boolean isImport) {
        Instant now = clock.instant();
        Window m = window(minutes, userId, now, Duration.ofMinutes(1));
        Window h = isImport ? window(hours, userId, now, Duration.ofHours(1)) : null;
        long wait = 0;
        if (m.count >= requestsPerMinute) wait = remaining(m, now, Duration.ofMinutes(1));
        if (h != null && h.count >= importsPerHour) wait = Math.max(wait, remaining(h, now, Duration.ofHours(1)));
        if (wait > 0) return wait;
        m.count++;
        if (h != null) h.count++;
        return 0;
    }

    private static Window window(Map<UUID, Window> map, UUID id, Instant now, Duration length) {
        Window w = map.computeIfAbsent(id, k -> new Window());
        if (w.start == null || !now.isBefore(w.start.plus(length))) {
            w.start = now;
            w.count = 0;
        }
        return w;
    }

    private static long remaining(Window w, Instant now, Duration length) {
        return Math.max(1, Duration.between(now, w.start.plus(length)).toSeconds());
    }
}
