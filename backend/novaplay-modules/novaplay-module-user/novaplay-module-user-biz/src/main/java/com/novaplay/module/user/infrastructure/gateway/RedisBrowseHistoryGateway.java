package com.novaplay.module.user.infrastructure.gateway;

import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.domain.gateway.BrowseHistoryGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Redis-backed browse history store (自动清理策略): a capped ZSet per
 * user - every record trims the set to BROWSE_CAPACITY and refreshes
 * the BROWSE_TTL retention window.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnBean(StringRedisTemplate.class)
public class RedisBrowseHistoryGateway implements BrowseHistoryGateway {

    private final StringRedisTemplate redisTemplate;

    @Override
    public void record(Long userId, Long companionId, long timestampMillis) {
        String key = UserCacheKeys.browseHistory(userId);
        redisTemplate.opsForZSet().add(key, String.valueOf(companionId), timestampMillis);
        // keep only the newest BROWSE_CAPACITY entries
        redisTemplate.opsForZSet().removeRange(key, 0, -(UserCacheKeys.BROWSE_CAPACITY + 1L));
        redisTemplate.expire(key, UserCacheKeys.BROWSE_TTL);
    }

    @Override
    public List<Long> recent(Long userId, int offset, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        Set<String> members = redisTemplate.opsForZSet().reverseRange(
                UserCacheKeys.browseHistory(userId), offset, (long) offset + limit - 1);
        if (members == null || members.isEmpty()) {
            return List.of();
        }
        return members.stream().map(Long::valueOf).toList();
    }

    @Override
    public long count(Long userId) {
        Long size = redisTemplate.opsForZSet().zCard(UserCacheKeys.browseHistory(userId));
        return size == null ? 0 : size;
    }

    @Override
    public void clear(Long userId) {
        redisTemplate.delete(UserCacheKeys.browseHistory(userId));
    }
}
