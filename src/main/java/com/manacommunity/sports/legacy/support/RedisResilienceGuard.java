package com.manacommunity.sports.legacy.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Slf4j
@Component("legacySportsRedisResilienceGuard")
public class RedisResilienceGuard {

    private record Entry(Object value, long freshUntil, long staleUntil) {}

    public record RedisCallResult<T>(boolean available, T value, RuntimeException error) {
        public RedisCallResult(boolean available, T value) {
            this(available, value, null);
        }
    }

    private final ConcurrentHashMap<String, Entry> localCache = new ConcurrentHashMap<>();

    public boolean isCircuitOpen() {
        return false;
    }

    public <T> T execute(String operation, Supplier<T> action, Supplier<T> fallback) {
        try {
            return action.get();
        } catch (RuntimeException e) {
            log.debug("Redis fallback for {}: {}", operation, e.getMessage());
            return fallback != null ? fallback.get() : null;
        }
    }

    public void executeVoid(String operation, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            log.debug("Redis void fallback for {}: {}", operation, e.getMessage());
        }
    }

    public <T> Optional<T> executeRedis(Supplier<T> redisOp) {
        try {
            return Optional.ofNullable(redisOp.get());
        } catch (RuntimeException e) {
            log.debug("Redis operation failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public void executeRedisVoid(Runnable redisOp) {
        executeRedis(() -> {
            redisOp.run();
            return Boolean.TRUE;
        });
    }

    public <T> RedisCallResult<T> executeRedisWithStatus(Supplier<T> redisOp) {
        try {
            return new RedisCallResult<>(true, redisOp.get(), null);
        } catch (RuntimeException e) {
            return new RedisCallResult<>(false, null, e);
        }
    }

    public void putLocal(String key, Object value) {
        putLocal(key, value, Duration.ofSeconds(5), Duration.ofSeconds(60));
    }

    public void putLocal(String key, Object value, Duration freshTtl, Duration staleTtl) {
        if (key == null || value == null) return;
        long now = System.currentTimeMillis();
        long fresh = now + (freshTtl != null ? freshTtl.toMillis() : 5000L);
        long stale = now + Math.max(fresh - now, staleTtl != null ? staleTtl.toMillis() : 60000L);
        localCache.put(key, new Entry(value, fresh, stale));
    }

    public <T> Optional<T> getLocalFresh(String key, Class<T> type) {
        return getLocal(key, type, false);
    }

    public <T> Optional<T> getLocalStaleTolerant(String key, Class<T> type) {
        return getLocal(key, type, true);
    }

    @SuppressWarnings("unchecked")
    private <T> Optional<T> getLocal(String key, Class<T> type, boolean allowStale) {
        if (key == null) return Optional.empty();
        Entry entry = localCache.get(key);
        if (entry == null) return Optional.empty();
        long now = System.currentTimeMillis();
        long limit = allowStale ? entry.staleUntil() : entry.freshUntil();
        if (now > limit) {
            if (allowStale) localCache.remove(key, entry);
            return Optional.empty();
        }
        Object v = entry.value();
        return (type == null || type.isInstance(v)) ? Optional.ofNullable((T) v) : Optional.empty();
    }

    public void evictLocal(String key) {
        if (key != null) localCache.remove(key);
    }

    public void requireDbFallbackPermitOrThrow() {
        // No-op in microservice fallback guard
    }

    public <T> T loadCoalescedFromDb(String key, Class<T> type, Supplier<T> dbLoader) {
        T loaded = dbLoader.get();
        if (key != null && loaded != null) {
            putLocal(key, loaded);
        }
        return loaded;
    }
}
