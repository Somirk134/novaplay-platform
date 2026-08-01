package com.novaplay.module.user.infrastructure.gateway;

import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.domain.gateway.BlacklistGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Redis-backed blacklist store: one ZSet per user scored by the block
 * timestamp so pages come back newest first.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnBean(StringRedisTemplate.class)
public class RedisBlacklistGateway implements BlacklistGateway {

    private final StringRedisTemplate redisTemplate;

    @Override
    public void block(Long userId, Long targetUserId, long timestampMillis) {
        redisTemplate.opsForZSet().add(
                UserCacheKeys.blacklist(userId), String.valueOf(targetUserId), timestampMillis);
    }

    @Override
    public void unblock(Long userId, Long targetUserId) {
        redisTemplate.opsForZSet().remove(
                UserCacheKeys.blacklist(userId), String.valueOf(targetUserId));
    }

    @Override
    public boolean isBlocked(Long userId, Long targetUserId) {
        return redisTemplate.opsForZSet().score(
                UserCacheKeys.blacklist(userId), String.valueOf(targetUserId)) != null;
    }

    @Override
    public long count(Long userId) {
        Long size = redisTemplate.opsForZSet().zCard(UserCacheKeys.blacklist(userId));
        return size == null ? 0 : size;
    }

    @Override
    public List<Long> page(Long userId, int offset, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        Set<String> members = redisTemplate.opsForZSet().reverseRange(
                UserCacheKeys.blacklist(userId), offset, (long) offset + limit - 1);
        if (members == null || members.isEmpty()) {
            return List.of();
        }
        return members.stream().map(Long::valueOf).toList();
    }
}
