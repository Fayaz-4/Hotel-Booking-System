package com.example.hotelbooking.service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.example.hotelbooking.config.AiProperties;
import com.example.hotelbooking.exception.RateLimitExceededException;

/**
 * Very lightweight in-memory rate limiter suitable for demos.
 *
 * It uses a fixed one-minute window per identifier (user id or IP).
 */
@Service
public class RateLimiterService {

    private static final long WINDOW_MILLIS = 60_000L;

    private final Map<String, Counter> counters = new ConcurrentHashMap<>();
    private final AiProperties aiProperties;

    public RateLimiterService(AiProperties aiProperties) {
        this.aiProperties = aiProperties;
    }

    public void assertWithinLimit(String prefix, String identifier) {
        if (identifier == null || identifier.isBlank()) {
            // If we cannot determine identity, do not rate limit aggressively.
            return;
        }

        int limit = aiProperties.getRateLimitPerUserPerMinute() != null
                ? aiProperties.getRateLimitPerUserPerMinute()
                : 60;

        long now = Instant.now().toEpochMilli();
        String key = prefix + ":" + identifier;

        Counter updated = counters.compute(key, (k, existing) -> {
            if (existing == null || now - existing.windowStartMs() > WINDOW_MILLIS) {
                return new Counter(now, 1);
            }
            return new Counter(existing.windowStartMs(), existing.count() + 1);
        });

        if (updated.count() > limit) {
            throw new RateLimitExceededException("Too many AI requests, please try again in a minute.");
        }
    }

    private record Counter(long windowStartMs, int count) {
    }
}

