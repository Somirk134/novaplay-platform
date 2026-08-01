package com.novaplay.module.auth.domain.gateway;

import java.time.Duration;

/**
 * Brute-force login protection port, backed by Redis in infrastructure
 * (002 表7-1: auth:login:fail:{identifier}, TTL 30min).
 *
 * <p>The key is an identifier-level dimension (phone hash / email hash),
 * so protection also covers login attempts against unknown accounts.
 */
public interface LoginProtectionGateway {

    /**
     * Record one login failure and return the accumulated failure count
     * within the sliding window.
     */
    int recordFailure(String identifierKey, Duration window);

    /**
     * Clear the failure counter after a successful login.
     */
    void resetFailures(String identifierKey);

    /**
     * Current failure count within the window (0 when absent).
     */
    int failureCount(String identifierKey);

    /**
     * Whether the identifier is temporarily locked.
     */
    boolean isLocked(String identifierKey);

    /**
     * Temporarily lock the identifier for the given duration.
     */
    void lock(String identifierKey, Duration duration);
}
