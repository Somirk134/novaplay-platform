package com.novaplay.framework.redis.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novaplay.common.cache.CacheService;
import com.novaplay.common.util.JsonUtils;
import com.novaplay.framework.redis.service.RedisCacheService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Redis auto configuration.
 */
@AutoConfiguration
@ConditionalOnBean(RedisConnectionFactory.class)
public class NovaPlayRedisAutoConfiguration {

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        return new StringRedisTemplate(factory);
    }

    @Bean
    public ObjectMapper redisObjectMapper() {
        return JsonUtils.mapper();
    }

    @Bean
    public CacheService cacheService(StringRedisTemplate stringRedisTemplate, ObjectMapper redisObjectMapper) {
        return new RedisCacheService(stringRedisTemplate, redisObjectMapper);
    }
}
