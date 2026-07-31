package com.novaplay.framework.web.config;

import com.novaplay.common.id.IdService;
import com.novaplay.common.id.SnowflakeIdService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Unified distributed ID generation auto configuration.
 */
@AutoConfiguration
@EnableConfigurationProperties(IdProperties.class)
public class NovaPlayIdAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public IdService idService(IdProperties properties) {
        return new SnowflakeIdService(properties.getWorkerId(), properties.getDatacenterId());
    }
}
