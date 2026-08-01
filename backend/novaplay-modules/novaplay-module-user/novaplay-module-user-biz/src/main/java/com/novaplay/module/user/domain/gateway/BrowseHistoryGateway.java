package com.novaplay.module.user.domain.gateway;

import java.util.List;

/**
 * Companion browse history store port (最近浏览).
 *
 * <p>No browse history table exists in the 003 design (search_history
 * belongs to the search domain); Redis with capacity/TTL based
 * auto-cleanup is the interim store - see the Design Gap Report.
 */
public interface BrowseHistoryGateway {

    /**
     * Record one browse; the implementation trims the history to its
     * capacity and refreshes the retention TTL (自动清理策略).
     */
    void record(Long userId, Long companionId, long timestampMillis);

    /**
     * Page of recently browsed companion IDs, newest first.
     */
    List<Long> recent(Long userId, int offset, int limit);

    long count(Long userId);

    void clear(Long userId);
}
