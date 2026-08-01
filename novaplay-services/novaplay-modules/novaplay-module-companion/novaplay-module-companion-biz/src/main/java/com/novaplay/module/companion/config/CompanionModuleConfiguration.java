package com.novaplay.module.companion.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import com.novaplay.module.companion.domain.gateway.GameCatalogGateway;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.infrastructure.mq.*;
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

import java.time.Clock;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.companion")
public class CompanionModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock companionClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public CompanionDomainService companionDomainService(
            CompanionRepository companionRepository,
            CompanionApplyRepository applyRepository,
            UserGateway userGateway,
            GameCatalogGateway gameCatalogGateway) {
        return new CompanionDomainService(companionRepository, applyRepository, userGateway, gameCatalogGateway);
    }

    @Configuration
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class CompanionMqConfiguration {

        @Bean
        public Queue companionUserBannedQueue() {
            return QueueFactory.durableWithDlx(UserBannedConsumer.QUEUE);
        }

        @Bean
        public Binding companionUserBannedBinding(Queue companionUserBannedQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(companionUserBannedQueue).to(exchange).with("user.banned");
        }

        @Bean
        public SimpleMessageListenerContainer companionUserBannedListener(
                ConnectionFactory connectionFactory, UserBannedConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(UserBannedConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
