package com.novaplay.framework.redis.service;

import com.novaplay.common.cache.CacheService;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-process cache used when Redis is not configured (e.g. standalone profile).
 */
public class InMemoryCacheService implements CacheService {

    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    @Override
    public void set(String key, Object value) {
        store.put(key, new Entry(value, null));
    }

    @Override
    public void set(String key, Object value, Duration ttl) {
        long expiresAt = System.currentTimeMillis() + ttl.toMillis();
        store.put(key, new Entry(value, expiresAt));
    }

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        Entry entry = store.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (entry.expiresAt != null && System.currentTimeMillis() > entry.expiresAt) {
            store.remove(key);
            return Optional.empty();
        }
        if (!type.isInstance(entry.value)) {
            return Optional.empty();
        }
        return Optional.of(type.cast(entry.value));
    }

    @Override
    public void delete(String key) {
        store.remove(key);
    }

    @Override
    public boolean exists(String key) {
        Entry entry = store.get(key);
        if (entry == null) {
            return false;
        }
        if (entry.expiresAt != null && System.currentTimeMillis() > entry.expiresAt) {
            store.remove(key);
            return false;
        }
        return true;
    }

    private record Entry(Object value, Long expiresAt) {
    }
}
