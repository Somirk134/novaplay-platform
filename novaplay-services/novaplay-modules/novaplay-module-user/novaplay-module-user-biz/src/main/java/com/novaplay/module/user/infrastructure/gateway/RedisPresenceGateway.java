package com.novaplay.module.user.infrastructure.gateway;

import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.domain.gateway.PresenceGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Redis-backed presence store: a TTL key marks the user online while a
 * persistent sibling key retains the last-online stamp after the TTL
 * expires.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnBean(StringRedisTemplate.class)
public class RedisPresenceGateway implements PresenceGateway {

    private final StringRedisTemplate redisTemplate;
    private final Clock clock;

    @Override
    public void markOnline(Long userId) {
        String stamp = LocalDateTime.now(clock).toString();
        redisTemplate.opsForValue().set(
                UserCacheKeys.presence(userId), stamp, UserCacheKeys.PRESENCE_TTL);
        redisTemplate.opsForValue().set(UserCacheKeys.lastOnline(userId), stamp);
    }

    @Override
    public boolean isOnline(Long userId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(UserCacheKeys.presence(userId)));
    }

    @Override
    public Optional<LocalDateTime> lastOnlineAt(Long userId) {
        String stamp = redisTemplate.opsForValue().get(UserCacheKeys.lastOnline(userId));
        return Optional.ofNullable(stamp).map(LocalDateTime::parse);
    }
}
