package com.novaplay.module.user.infrastructure.gateway.memory;

import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory follow relation store when Redis is not available.
 */
@Component
@ConditionalOnMissingBean(StringRedisTemplate.class)
public class InMemoryFollowRelationGateway implements FollowRelationGateway {

    private final Map<Long, Map<Long, Long>> following = new ConcurrentHashMap<>();
    private final Map<Long, Map<Long, Long>> followers = new ConcurrentHashMap<>();

    @Override
    public void follow(Long userId, Long targetUserId, long timestampMillis) {
        following.computeIfAbsent(userId, k -> new ConcurrentHashMap<>()).put(targetUserId, timestampMillis);
        followers.computeIfAbsent(targetUserId, k -> new ConcurrentHashMap<>()).put(userId, timestampMillis);
    }

    @Override
    public void unfollow(Long userId, Long targetUserId) {
        Map<Long, Long> f = following.get(userId);
        if (f != null) {
            f.remove(targetUserId);
        }
        Map<Long, Long> fs = followers.get(targetUserId);
        if (fs != null) {
            fs.remove(userId);
        }
    }

    @Override
    public boolean isFollowing(Long userId, Long targetUserId) {
        Map<Long, Long> f = following.get(userId);
        return f != null && f.containsKey(targetUserId);
    }

    @Override
    public long followingCount(Long userId) {
        Map<Long, Long> f = following.get(userId);
        return f == null ? 0 : f.size();
    }

    @Override
    public long followerCount(Long userId) {
        Map<Long, Long> f = followers.get(userId);
        return f == null ? 0 : f.size();
    }

    @Override
    public List<Long> followingPage(Long userId, int offset, int limit) {
        return page(following.get(userId), offset, limit);
    }

    @Override
    public List<Long> followerPage(Long userId, int offset, int limit) {
        return page(followers.get(userId), offset, limit);
    }

    private List<Long> page(Map<Long, Long> relations, int offset, int limit) {
        if (relations == null || relations.isEmpty() || limit <= 0) {
            return List.of();
        }
        List<Long> ids = new ArrayList<>(relations.keySet());
        ids.sort(Comparator.comparing(relations::get).reversed());
        int from = Math.min(offset, ids.size());
        int to = Math.min(from + limit, ids.size());
        return ids.subList(from, to);
    }
}
