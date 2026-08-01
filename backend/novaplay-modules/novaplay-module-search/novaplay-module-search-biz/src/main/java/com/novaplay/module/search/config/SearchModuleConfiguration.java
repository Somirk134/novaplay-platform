package com.novaplay.module.search.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.game.api.event.GameEventTopics;
import com.novaplay.module.governance.api.event.ReviewEventTopics;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.studio.api.event.StudioEventTopics;
import com.novaplay.module.search.domain.repository.*;
import com.novaplay.module.search.domain.service.*;
import com.novaplay.module.search.infrastructure.mq.SearchIndexConsumer;
import com.novaplay.module.search.infrastructure.support.SearchMqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import java.time.Clock;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.search")
@EnableScheduling
public class SearchModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock searchClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    @Profile("!standalone")
    @ConditionalOnBean(SearchHistoryRepository.class)
    public SearchHistoryDomainService searchHistoryDomainService(SearchHistoryRepository repository) {
        return new SearchHistoryDomainService(repository);
    }

    @Bean
    @Profile("!standalone")
    @ConditionalOnBean(HotKeywordRepository.class)
    public HotKeywordDomainService hotKeywordDomainService(HotKeywordRepository repository) {
        return new HotKeywordDomainService(repository);
    }

    @Bean
    @Profile("!standalone")
    @ConditionalOnBean(SearchTagRepository.class)
    public SearchTagDomainService searchTagDomainService(SearchTagRepository repository) {
        return new SearchTagDomainService(repository);
    }

    @Bean
    @Profile("!standalone")
    public SearchDomainService searchDomainService(com.novaplay.module.search.domain.gateway.SearchGateway gateway) {
        return new SearchDomainService(gateway);
    }

    @Bean
    @Profile("!standalone")
    public SuggestDomainService suggestDomainService(com.novaplay.module.search.domain.gateway.SearchGateway gateway) {
        return new SuggestDomainService(gateway);
    }

    @Configuration
    @Profile("!standalone")
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class SearchMqConfiguration {

        private Binding bind(Queue queue, String routingKey) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(queue).to(exchange).with(routingKey);
        }

        @Bean
        public Queue searchIndexQueue() {
            return QueueFactory.durableWithDlx(SearchIndexConsumer.QUEUE);
        }

        @Bean public Binding searchGameCreatedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, GameEventTopics.GAME_CREATED); }
        @Bean public Binding searchGameUpdatedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, GameEventTopics.GAME_UPDATED); }
        @Bean public Binding searchGameDisabledBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, GameEventTopics.GAME_DISABLED); }
        @Bean public Binding searchCompanionCertifiedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.CERTIFIED); }
        @Bean public Binding searchCompanionBannedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.BANNED); }
        @Bean public Binding searchCompanionOnlineBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.ONLINE_CHANGED); }
        @Bean public Binding searchCompanionPriceBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.PRICE_CHANGED); }
        @Bean public Binding searchServiceChangedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.SERVICE_CHANGED); }
        @Bean public Binding searchServicePublishedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.SERVICE_PUBLISHED); }
        @Bean public Binding searchServiceUnpublishedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.SERVICE_UNPUBLISHED); }
        @Bean public Binding searchStudioProfileBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, StudioEventTopics.PROFILE_CHANGED); }
        @Bean public Binding searchStudioDisabledBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, StudioEventTopics.DISABLED); }
        @Bean public Binding searchReviewApprovedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, ReviewEventTopics.APPROVED); }
        @Bean public Binding searchReviewDeletedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, ReviewEventTopics.DELETED); }
        @Bean public Binding searchReviewUpdatedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, ReviewEventTopics.UPDATED); }
        @Bean public Binding searchOrderCompletedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, OrderEventTopics.COMPLETED); }

        @Bean
        public SimpleMessageListenerContainer searchIndexListener(ConnectionFactory connectionFactory,
                                                                  SearchIndexConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(SearchIndexConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
