package com.novaplay.framework.redis.lock;

import com.novaplay.common.exception.SystemException;
import com.novaplay.common.lock.DistributedLockService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redisson-backed {@link DistributedLockService} implementation.
 */
@RequiredArgsConstructor
public class RedissonDistributedLockService implements DistributedLockService {

    private static final String LOCK_PREFIX = "novaplay:lock:";

    private final RedissonClient redissonClient;

    @Override
    public boolean tryLock(String key, Duration waitTime, Duration leaseTime) {
        RLock lock = redissonClient.getLock(LOCK_PREFIX + key);
        try {
            return lock.tryLock(waitTime.toMillis(), leaseTime.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public void unlock(String key) {
        RLock lock = redissonClient.getLock(LOCK_PREFIX + key);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    @Override
    public <T> T executeWithLock(String key, Duration waitTime, Duration leaseTime, Supplier<T> action) {
        if (!tryLock(key, waitTime, leaseTime)) {
            throw new SystemException("Failed to acquire lock: " + key);
        }
        try {
            return action.get();
        } finally {
            unlock(key);
        }
    }
}
