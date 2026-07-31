package com.novaplay.module.auth.infrastructure.gateway;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.auth.application.support.AuthCacheKeys;
import com.novaplay.module.auth.domain.gateway.LoginProtectionGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Redis-backed brute-force protection (002 表7-1). The read-increment-set
 * sequence is not atomic; a slightly under-counted burst is acceptable
 * for this control and keeps the CacheService contract minimal.
 */
@Component
@RequiredArgsConstructor
public class LoginProtectionGatewayImpl implements LoginProtectionGateway {

    private final CacheService cacheService;

    @Override
    public int recordFailure(String identifierKey, Duration window) {
        int next = failureCount(identifierKey) + 1;
        cacheService.set(AuthCacheKeys.loginFail(identifierKey), next, window);
        return next;
    }

    @Override
    public void resetFailures(String identifierKey) {
        cacheService.delete(AuthCacheKeys.loginFail(identifierKey));
    }

    @Override
    public int failureCount(String identifierKey) {
        return cacheService.get(AuthCacheKeys.loginFail(identifierKey), Integer.class).orElse(0);
    }

    @Override
    public boolean isLocked(String identifierKey) {
        return cacheService.exists(AuthCacheKeys.loginLock(identifierKey));
    }

    @Override
    public void lock(String identifierKey, Duration duration) {
        cacheService.set(AuthCacheKeys.loginLock(identifierKey), Boolean.TRUE, duration);
    }
}
