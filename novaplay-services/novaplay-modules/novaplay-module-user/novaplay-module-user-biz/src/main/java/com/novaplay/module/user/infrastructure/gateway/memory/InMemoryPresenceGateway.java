package com.novaplay.module.user.infrastructure.gateway.memory;

import com.novaplay.module.user.domain.gateway.PresenceGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory presence store when Redis is not available.
 */
@Component
@ConditionalOnMissingBean(StringRedisTemplate.class)
public class InMemoryPresenceGateway implements PresenceGateway {

    private final Map<Long, LocalDateTime> lastSeen = new ConcurrentHashMap<>();

    @Override
    public void markOnline(Long userId) {
        lastSeen.put(userId, LocalDateTime.now());
    }

    @Override
    public boolean isOnline(Long userId) {
        return lastSeen.containsKey(userId);
    }

    @Override
    public Optional<LocalDateTime> lastOnlineAt(Long userId) {
        return Optional.ofNullable(lastSeen.get(userId));
    }
}
