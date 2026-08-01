package com.novaplay.common.lock;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Unified distributed lock contract.
 *
 * <p>Backed by Redisson in {@code novaplay-framework-redis}.
 */
public interface DistributedLockService {

    /**
     * Try to acquire the lock within {@code waitTime}; auto release after {@code leaseTime}.
     */
    boolean tryLock(String key, Duration waitTime, Duration leaseTime);

    /**
     * Release the lock held by the current thread.
     */
    void unlock(String key);

    /**
     * Execute {@code action} under the lock, releasing it afterwards.
     *
     * @throws com.novaplay.common.exception.SystemException if the lock cannot be acquired
     */
    <T> T executeWithLock(String key, Duration waitTime, Duration leaseTime, Supplier<T> action);
}
