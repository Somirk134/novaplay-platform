package com.novaplay.framework.redis.config;

import com.novaplay.common.cache.CacheService;
import com.novaplay.framework.redis.service.InMemoryCacheService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Fallback cache when Redis is not available (standalone profile).
 */
@AutoConfiguration
@ConditionalOnMissingBean(CacheService.class)
public class NovaPlayInMemoryCacheAutoConfiguration {

    @Bean
  public CacheService cacheService() {
        return new InMemoryCacheService();
    }
}
