package com.novaplay.module.user.infrastructure.gateway;

import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Redis-backed follow relation store: two mirrored ZSets per user
 * (following / followers) scored by the follow timestamp so pages come
 * back newest first.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnBean(StringRedisTemplate.class)
public class RedisFollowRelationGateway implements FollowRelationGateway {

    private final StringRedisTemplate redisTemplate;

    @Override
    public void follow(Long userId, Long targetUserId, long timestampMillis) {
        redisTemplate.opsForZSet().add(
                UserCacheKeys.following(userId), String.valueOf(targetUserId), timestampMillis);
        redisTemplate.opsForZSet().add(
                UserCacheKeys.followers(targetUserId), String.valueOf(userId), timestampMillis);
    }

    @Override
    public void unfollow(Long userId, Long targetUserId) {
        redisTemplate.opsForZSet().remove(
                UserCacheKeys.following(userId), String.valueOf(targetUserId));
        redisTemplate.opsForZSet().remove(
                UserCacheKeys.followers(targetUserId), String.valueOf(userId));
    }

    @Override
    public boolean isFollowing(Long userId, Long targetUserId) {
        return redisTemplate.opsForZSet().score(
                UserCacheKeys.following(userId), String.valueOf(targetUserId)) != null;
    }

    @Override
    public long followingCount(Long userId) {
        Long size = redisTemplate.opsForZSet().zCard(UserCacheKeys.following(userId));
        return size == null ? 0 : size;
    }

    @Override
    public long followerCount(Long userId) {
        Long size = redisTemplate.opsForZSet().zCard(UserCacheKeys.followers(userId));
        return size == null ? 0 : size;
    }

    @Override
    public List<Long> followingPage(Long userId, int offset, int limit) {
        return pageOf(UserCacheKeys.following(userId), offset, limit);
    }

    @Override
    public List<Long> followerPage(Long userId, int offset, int limit) {
        return pageOf(UserCacheKeys.followers(userId), offset, limit);
    }

    private List<Long> pageOf(String key, int offset, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        Set<String> members = redisTemplate.opsForZSet()
                .reverseRange(key, offset, (long) offset + limit - 1);
        if (members == null || members.isEmpty()) {
            return List.of();
        }
        return members.stream().map(Long::valueOf).toList();
    }
}
