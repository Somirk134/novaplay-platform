package com.novaplay.framework.redis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novaplay.common.cache.CacheService;
import com.novaplay.common.util.JsonUtils;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-process cache used when Redis is not configured (e.g. standalone profile).
 */
public class InMemoryCacheService implements CacheService {

    private final ObjectMapper objectMapper;
    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    public InMemoryCacheService() {
        this.objectMapper = JsonUtils.mapper();
    }

    @Override
    public void set(String key, Object value) {
        store.put(key, new Entry(serialize(value), null));
    }

    @Override
    public void set(String key, Object value, Duration ttl) {
        long expiresAt = System.currentTimeMillis() + ttl.toMillis();
        store.put(key, new Entry(serialize(value), expiresAt));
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
        try {
            if (type == String.class) {
                return Optional.of(type.cast(entry.value));
            }
            return Optional.of(objectMapper.readValue(entry.value, type));
        } catch (Exception e) {
            throw new IllegalArgumentException("In-memory cache deserialize failed", e);
        }
    }

    @Override
    public void delete(String key) {
        store.remove(key);
    }

    @Override
    public boolean exists(String key) {
        return get(key, String.class).isPresent();
    }

    private String serialize(Object value) {
        if (value instanceof String str) {
            return str;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("In-memory cache serialize failed", e);
        }
    }

    private record Entry(String value, Long expiresAt) {
    }
}
