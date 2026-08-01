package com.novaplay.module.studio.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.studio.domain.gateway.CompanionGateway;
import com.novaplay.module.studio.domain.gateway.UserGateway;
import com.novaplay.module.studio.domain.repository.StudioApplyRepository;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import com.novaplay.module.studio.domain.service.StudioDomainService;
import com.novaplay.module.studio.infrastructure.mq.*;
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
@ComponentScan(basePackages = "com.novaplay.module.studio")
public class StudioModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock studioClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public StudioDomainService studioDomainService(
            StudioRepository studioRepository,
            StudioApplyRepository applyRepository,
            StudioMemberRepository memberRepository,
            UserGateway userGateway,
            CompanionGateway companionGateway) {
        return new StudioDomainService(studioRepository, applyRepository, memberRepository,
                userGateway, companionGateway);
    }

    @Configuration
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class StudioMqConfiguration {

        @Bean
        public Queue studioCompanionQuitQueue() {
            return QueueFactory.durableWithDlx(CompanionQuitConsumer.QUEUE);
        }

        @Bean
        public Binding studioCompanionQuitBinding(Queue studioCompanionQuitQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(studioCompanionQuitQueue).to(exchange)
                    .with(CompanionEventTopics.QUIT);
        }

        @Bean
        public SimpleMessageListenerContainer studioCompanionQuitListener(
                ConnectionFactory connectionFactory, CompanionQuitConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(CompanionQuitConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }

        @Bean
        public Queue studioUserBannedQueue() {
            return QueueFactory.durableWithDlx(StudioUserBannedConsumer.QUEUE);
        }

        @Bean
        public Binding studioUserBannedBinding(Queue studioUserBannedQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(studioUserBannedQueue).to(exchange).with("user.banned");
        }

        @Bean
        public SimpleMessageListenerContainer studioUserBannedListener(
                ConnectionFactory connectionFactory, StudioUserBannedConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(StudioUserBannedConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }

        @Bean
        public Queue studioOrderCompletedQueue() {
            return QueueFactory.durableWithDlx(StudioOrderCompletedConsumer.QUEUE);
        }

        @Bean
        public Binding studioOrderCompletedBinding(Queue studioOrderCompletedQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(studioOrderCompletedQueue).to(exchange).with("order.completed");
        }

        @Bean
        public SimpleMessageListenerContainer studioOrderCompletedListener(
                ConnectionFactory connectionFactory, StudioOrderCompletedConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(StudioOrderCompletedConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }

        @Bean
        public Queue studioAuditCompletedQueue() {
            return QueueFactory.durableWithDlx(StudioAuditCompletedConsumer.QUEUE);
        }

        @Bean
        public Binding studioAuditCompletedBinding(Queue studioAuditCompletedQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(studioAuditCompletedQueue).to(exchange).with("audit.completed");
        }

        @Bean
        public SimpleMessageListenerContainer studioAuditCompletedListener(
                ConnectionFactory connectionFactory, StudioAuditCompletedConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(StudioAuditCompletedConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
