package com.novaplay.module.auth.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Account temporary-lock policy thresholds and windows.
 */
class AccountLockPolicyTest {

    private final AccountLockPolicy policy = new AccountLockPolicy();

    @Test
    @DisplayName("shouldLock triggers only at or above the 5-failure threshold")
    void shouldLock() {
        assertThat(policy.shouldLock(4)).isFalse();
        assertThat(policy.shouldLock(5)).isTrue();
        assertThat(policy.shouldLock(6)).isTrue();
    }

    @Test
    @DisplayName("policy exposes the documented 002 表7-1 constants")
    void constants() {
        assertThat(policy.maxFailures()).isEqualTo(5);
        assertThat(AccountLockPolicy.MAX_FAILURES).isEqualTo(5);
        assertThat(policy.failureWindow()).isEqualTo(Duration.ofMinutes(30));
        assertThat(policy.lockDuration()).isEqualTo(Duration.ofMinutes(30));
    }
}
