package com.novaplay.framework.web.config;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.framework.web.event.SpringDomainEventPublisher;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;

/**
 * Domain event infrastructure auto configuration.
 */
@AutoConfiguration
public class NovaPlayEventAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public DomainEventPublisher domainEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        return new SpringDomainEventPublisher(applicationEventPublisher);
    }
}
