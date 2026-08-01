package com.novaplay.module.user.infrastructure.gateway.memory;

import com.novaplay.module.user.domain.gateway.CreditFreezeGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory credit freeze flag when Redis is not available.
 */
@Component
@ConditionalOnMissingBean(StringRedisTemplate.class)
public class InMemoryCreditFreezeGateway implements CreditFreezeGateway {

    private final Map<Long, String> frozen = new ConcurrentHashMap<>();

    @Override
    public void freeze(Long userId, String reason) {
        frozen.put(userId, reason == null ? "" : reason);
    }

    @Override
    public void unfreeze(Long userId) {
        frozen.remove(userId);
    }

    @Override
    public boolean isFrozen(Long userId) {
        return frozen.containsKey(userId);
    }
}
