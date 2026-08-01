package com.novaplay.module.auth.domain.service;

import java.time.Duration;

/**
 * Account temporary-lock policy: 5 consecutive failures within the
 * 30-minute window lock the identifier for 30 minutes
 * (002 表7-1: auth:login:fail TTL 30min).
 */
public class AccountLockPolicy {

    public static final int MAX_FAILURES = 5;
    public static final Duration FAILURE_WINDOW = Duration.ofMinutes(30);
    public static final Duration LOCK_DURATION = Duration.ofMinutes(30);

    /**
     * Whether the accumulated failure count triggers a lock.
     */
    public boolean shouldLock(int failureCount) {
        return failureCount >= MAX_FAILURES;
    }

    public int maxFailures() {
        return MAX_FAILURES;
    }

    public Duration failureWindow() {
        return FAILURE_WINDOW;
    }

    public Duration lockDuration() {
        return LOCK_DURATION;
    }
}
