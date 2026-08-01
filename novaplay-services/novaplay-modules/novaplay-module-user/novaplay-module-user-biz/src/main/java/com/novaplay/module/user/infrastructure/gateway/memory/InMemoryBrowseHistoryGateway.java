package com.novaplay.module.user.infrastructure.gateway.memory;

import com.novaplay.module.user.domain.gateway.BrowseHistoryGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory browse history when Redis is not available.
 */
@Component
@ConditionalOnMissingBean(StringRedisTemplate.class)
public class InMemoryBrowseHistoryGateway implements BrowseHistoryGateway {

    private static final int CAPACITY = 50;

    private final Map<Long, Map<Long, Long>> store = new ConcurrentHashMap<>();

    @Override
    public void record(Long userId, Long companionId, long timestampMillis) {
        Map<Long, Long> history = store.computeIfAbsent(userId, k -> new ConcurrentHashMap<>());
        history.put(companionId, timestampMillis);
        if (history.size() > CAPACITY) {
            Long oldest = history.entrySet().stream()
                    .min(Comparator.comparingLong(Map.Entry::getValue))
                    .map(Map.Entry::getKey)
                    .orElse(null);
            if (oldest != null) {
                history.remove(oldest);
            }
        }
    }

    @Override
    public List<Long> recent(Long userId, int offset, int limit) {
        Map<Long, Long> history = store.get(userId);
        if (history == null || history.isEmpty() || limit <= 0) {
            return List.of();
        }
        List<Long> ids = new ArrayList<>(history.keySet());
        ids.sort(Comparator.comparing(history::get).reversed());
        int from = Math.min(offset, ids.size());
        int to = Math.min(from + limit, ids.size());
        return ids.subList(from, to);
    }

    @Override
    public long count(Long userId) {
        Map<Long, Long> history = store.get(userId);
        return history == null ? 0 : history.size();
    }

    @Override
    public void clear(Long userId) {
        store.remove(userId);
    }
}
