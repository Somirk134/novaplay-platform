package com.novaplay.common.cache;

import java.time.Duration;
import java.util.Optional;

/**
 * Unified cache service contract.
 */
public interface CacheService {

    void set(String key, Object value);

    void set(String key, Object value, Duration ttl);

    <T> Optional<T> get(String key, Class<T> type);

    void delete(String key);

    boolean exists(String key);
}
