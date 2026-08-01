package com.novaplay.module.user.infrastructure.gateway.memory;

import com.novaplay.module.user.domain.gateway.BlacklistGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory blacklist store when Redis is not available.
 */
@Component
@ConditionalOnMissingBean(StringRedisTemplate.class)
public class InMemoryBlacklistGateway implements BlacklistGateway {

    private final Map<Long, Map<Long, Long>> store = new ConcurrentHashMap<>();

    @Override
    public void block(Long userId, Long targetUserId, long timestampMillis) {
        store.computeIfAbsent(userId, k -> new ConcurrentHashMap<>()).put(targetUserId, timestampMillis);
    }

    @Override
    public void unblock(Long userId, Long targetUserId) {
        Map<Long, Long> blocked = store.get(userId);
        if (blocked != null) {
            blocked.remove(targetUserId);
        }
    }

    @Override
    public boolean isBlocked(Long userId, Long targetUserId) {
        Map<Long, Long> blocked = store.get(userId);
        return blocked != null && blocked.containsKey(targetUserId);
    }

    @Override
    public long count(Long userId) {
        Map<Long, Long> blocked = store.get(userId);
        return blocked == null ? 0 : blocked.size();
    }

    @Override
    public List<Long> page(Long userId, int offset, int limit) {
        Map<Long, Long> blocked = store.get(userId);
        if (blocked == null || blocked.isEmpty() || limit <= 0) {
            return List.of();
        }
        List<Long> ids = new ArrayList<>(blocked.keySet());
        ids.sort(Comparator.comparing(blocked::get).reversed());
        int from = Math.min(offset, ids.size());
        int to = Math.min(from + limit, ids.size());
        return ids.subList(from, to);
    }
}
