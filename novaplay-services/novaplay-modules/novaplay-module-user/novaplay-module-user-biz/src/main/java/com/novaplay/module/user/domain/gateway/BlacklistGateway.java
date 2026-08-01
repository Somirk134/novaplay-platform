package com.novaplay.module.user.domain.gateway;

import java.util.List;

/**
 * User-to-user blacklist store port (黑名单).
 *
 * <p>No user-level blacklist table exists in the 003 design (only the
 * platform-level risk_blacklist); Redis is the interim store - see the
 * Design Gap Report.
 */
public interface BlacklistGateway {

    void block(Long userId, Long targetUserId, long timestampMillis);

    void unblock(Long userId, Long targetUserId);

    /**
     * Whether {@code userId} has blocked {@code targetUserId}.
     */
    boolean isBlocked(Long userId, Long targetUserId);

    long count(Long userId);

    /**
     * Page of blocked user IDs, newest first.
     */
    List<Long> page(Long userId, int offset, int limit);
}
