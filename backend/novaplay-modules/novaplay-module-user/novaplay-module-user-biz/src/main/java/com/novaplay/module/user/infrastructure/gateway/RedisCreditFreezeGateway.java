package com.novaplay.module.user.infrastructure.gateway;

import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.domain.gateway.CreditFreezeGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis-backed credit freeze flag store; the key value carries the
 * freeze reason for diagnostics.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnBean(StringRedisTemplate.class)
public class RedisCreditFreezeGateway implements CreditFreezeGateway {

    private final StringRedisTemplate redisTemplate;

    @Override
    public void freeze(Long userId, String reason) {
        redisTemplate.opsForValue().set(
                UserCacheKeys.creditFreeze(userId), reason == null ? "" : reason);
    }

    @Override
    public void unfreeze(Long userId) {
        redisTemplate.delete(UserCacheKeys.creditFreeze(userId));
    }

    @Override
    public boolean isFrozen(Long userId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(UserCacheKeys.creditFreeze(userId)));
    }
}
