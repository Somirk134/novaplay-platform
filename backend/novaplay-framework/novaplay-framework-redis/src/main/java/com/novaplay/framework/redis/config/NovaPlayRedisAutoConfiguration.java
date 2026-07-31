package com.novaplay.framework.redis.config;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.lock.DistributedLockService;
import com.novaplay.common.util.JsonUtils;
import com.novaplay.framework.redis.lock.RedissonDistributedLockService;
import com.novaplay.framework.redis.service.RedisCacheService;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis auto configuration: templates, cache service abstraction and
 * Redisson-backed distributed lock. Keys always use the string
 * serializer; object values are stored as JSON.
 */
@AutoConfiguration
@ConditionalOnBean(RedisConnectionFactory.class)
public class NovaPlayRedisAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        return new StringRedisTemplate(factory);
    }

    @Bean
    @ConditionalOnMissingBean(name = "redisTemplate")
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer valueSerializer = new GenericJackson2JsonRedisSerializer();
        template.setKeySerializer(keySerializer);
        template.setHashKeySerializer(keySerializer);
        template.setValueSerializer(valueSerializer);
        template.setHashValueSerializer(valueSerializer);
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    @ConditionalOnMissingBean
    public CacheService cacheService(StringRedisTemplate stringRedisTemplate) {
        return new RedisCacheService(stringRedisTemplate, JsonUtils.mapper());
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(RedissonClient.class)
    @ConditionalOnBean(RedissonClient.class)
    public DistributedLockService distributedLockService(RedissonClient redissonClient) {
        return new RedissonDistributedLockService(redissonClient);
    }
}
