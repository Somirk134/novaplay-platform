package com.novaplay.module.auth.infrastructure.gateway;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.auth.application.support.AuthCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Redis-backed brute-force protection: the read-increment-set counter and
 * the lock flag both delegate to the CacheService under the auth key layout.
 */
@ExtendWith(MockitoExtension.class)
class LoginProtectionGatewayImplTest {

    private static final String KEY = "password:13800138000";

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private LoginProtectionGatewayImpl gateway;

    @Test
    @DisplayName("recordFailure increments the stored count and writes it back with the window TTL")
    void recordFailure_increments() {
        Duration window = Duration.ofMinutes(30);
        when(cacheService.get(AuthCacheKeys.loginFail(KEY), Integer.class)).thenReturn(Optional.of(2));

        int next = gateway.recordFailure(KEY, window);

        assertThat(next).isEqualTo(3);
        verify(cacheService).set(AuthCacheKeys.loginFail(KEY), 3, window);
    }

    @Test
    @DisplayName("failureCount defaults to zero when nothing is stored")
    void failureCount_defaultsToZero() {
        when(cacheService.get(AuthCacheKeys.loginFail(KEY), Integer.class)).thenReturn(Optional.empty());
        assertThat(gateway.failureCount(KEY)).isZero();
    }

    @Test
    @DisplayName("isLocked reflects the presence of the lock key")
    void isLocked_reflectsLockKey() {
        when(cacheService.exists(AuthCacheKeys.loginLock(KEY))).thenReturn(true);
        assertThat(gateway.isLocked(KEY)).isTrue();
    }

    @Test
    @DisplayName("lock writes a lock flag with the given duration")
    void lock_writesFlag() {
        Duration duration = Duration.ofMinutes(30);
        gateway.lock(KEY, duration);
        verify(cacheService).set(AuthCacheKeys.loginLock(KEY), Boolean.TRUE, duration);
    }

    @Test
    @DisplayName("resetFailures deletes the failure counter")
    void resetFailures_deletesCounter() {
        gateway.resetFailures(KEY);
        verify(cacheService).delete(AuthCacheKeys.loginFail(KEY));
    }
}
