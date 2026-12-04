package com.finankal.api.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimiterTest {

    private static class MutableClock extends Clock {
        Instant now = Instant.parse("2026-12-03T10:00:00Z");
        public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(java.time.ZoneId z) { return this; }
        public Instant instant() { return now; }
    }

    private final MutableClock clock = new MutableClock();
    private final RateLimiter limiter = new RateLimiter(500, 100, clock);
    private final UUID a = UUID.randomUUID();

    @Test
    void requestsPerMinute() {
        for (int i = 0; i < 500; i++) assertEquals(0, limiter.retryAfterSeconds(a, false));
        long wait = limiter.retryAfterSeconds(a, false);
        assertTrue(wait > 0 && wait <= 60, "wait " + wait);
        clock.now = clock.now.plus(Duration.ofSeconds(60));
        assertEquals(0, limiter.retryAfterSeconds(a, false));
    }

    @Test
    void importsPerHour() {
        for (int i = 0; i < 100; i++) assertEquals(0, limiter.retryAfterSeconds(a, true));
        long wait = limiter.retryAfterSeconds(a, true);
        assertTrue(wait > 0 && wait <= 3600, "wait " + wait);
    }

    @Test
    void importCountsTowardRequestLimit() {
        var l = new RateLimiter(1, 100, clock);
        assertEquals(0, l.retryAfterSeconds(a, true));
        assertTrue(l.retryAfterSeconds(a, false) > 0);
    }

    @Test
    void usersIndependent() {
        for (int i = 0; i < 500; i++) limiter.retryAfterSeconds(a, false);
        assertTrue(limiter.retryAfterSeconds(a, false) > 0);
        assertEquals(0, limiter.retryAfterSeconds(UUID.randomUUID(), false));
    }
}
