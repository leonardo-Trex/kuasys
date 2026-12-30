package br.unitins.security;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class RateLimiterService {

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final Clock clock;

    public RateLimiterService() {
        this(Clock.systemUTC());
    }

    RateLimiterService(Clock clock) {
        this.clock = clock;
    }

    public RateLimitDecision tryConsume(String key, int maxRequests, long windowSeconds) {
        long nowMillis = clock.millis();
        long windowMillis = Math.max(1L, windowSeconds) * 1000L;

        Window updated = windows.compute(key, (k, existing) -> {
            if (existing == null || nowMillis >= existing.resetAtMillis) {
                return new Window(1, nowMillis + windowMillis);
            }
            return new Window(existing.count + 1, existing.resetAtMillis);
        });

        boolean allowed = updated.count <= maxRequests;
        int remaining = Math.max(0, maxRequests - updated.count);
        long retryAfterSeconds = Math.max(1L, (long) Math.ceil((updated.resetAtMillis - nowMillis) / 1000.0));

        return new RateLimitDecision(allowed, maxRequests, remaining, retryAfterSeconds);
    }

    public void reset() {
        windows.clear();
    }

    public record RateLimitDecision(
            boolean allowed,
            int limit,
            int remaining,
            long retryAfterSeconds
    ) {
    }

    private record Window(int count, long resetAtMillis) {
    }
}
