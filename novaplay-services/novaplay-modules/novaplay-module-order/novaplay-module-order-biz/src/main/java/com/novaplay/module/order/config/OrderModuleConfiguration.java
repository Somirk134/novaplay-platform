package com.novaplay.module.order.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.order.domain.gateway.*;
import com.novaplay.module.order.domain.repository.OrderRepository;
import com.novaplay.module.order.domain.service.OrderDomainService;
import com.novaplay.module.order.infrastructure.mq.*;
import com.novaplay.module.studio.api.event.StudioEventTopics;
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
@ComponentScan(basePackages = "com.novaplay.module.order")
public class OrderModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock orderClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public OrderDomainService orderDomainService(
            OrderRepository orderRepository,
            UserGateway userGateway,
            CompanionGateway companionGateway,
            StudioGateway studioGateway,
            GameGateway gameGateway) {
        return new OrderDomainService(orderRepository, userGateway, companionGateway,
                studioGateway, gameGateway);
    }

    @Configuration
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class OrderMqConfiguration {

        @Bean
        public Queue orderPaymentSuccessQueue() {
            return QueueFactory.durableWithDlx(PaymentSuccessConsumer.QUEUE);
        }

        @Bean
        public Binding orderPaymentSuccessBinding(Queue orderPaymentSuccessQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(orderPaymentSuccessQueue).to(exchange)
                    .with(PaymentSuccessConsumer.ROUTING_KEY);
        }

        @Bean
        public SimpleMessageListenerContainer orderPaymentSuccessListener(
                ConnectionFactory connectionFactory, PaymentSuccessConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(PaymentSuccessConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }

        @Bean
        public Queue orderPaymentRefundSuccessQueue() {
            return QueueFactory.durableWithDlx(PaymentRefundSuccessConsumer.QUEUE);
        }

        @Bean
        public Binding orderPaymentRefundSuccessBinding(Queue orderPaymentRefundSuccessQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(orderPaymentRefundSuccessQueue).to(exchange)
                    .with(PaymentRefundSuccessConsumer.ROUTING_KEY);
        }

        @Bean
        public SimpleMessageListenerContainer orderPaymentRefundSuccessListener(
                ConnectionFactory connectionFactory, PaymentRefundSuccessConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(PaymentRefundSuccessConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }

        @Bean
        public Queue orderCompanionQuitQueue() {
            return QueueFactory.durableWithDlx(CompanionQuitConsumer.QUEUE);
        }

        @Bean
        public Binding orderCompanionQuitBinding(Queue orderCompanionQuitQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(orderCompanionQuitQueue).to(exchange)
                    .with(CompanionEventTopics.QUIT);
        }

        @Bean
        public SimpleMessageListenerContainer orderCompanionQuitListener(
                ConnectionFactory connectionFactory, CompanionQuitConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(CompanionQuitConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }

        @Bean
        public Queue orderUserBannedQueue() {
            return QueueFactory.durableWithDlx(UserBannedConsumer.QUEUE);
        }

        @Bean
        public Binding orderUserBannedBinding(Queue orderUserBannedQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(orderUserBannedQueue).to(exchange).with("user.banned");
        }

        @Bean
        public SimpleMessageListenerContainer orderUserBannedListener(
                ConnectionFactory connectionFactory, UserBannedConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(UserBannedConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }

        @Bean
        public Queue orderStudioDisabledQueue() {
            return QueueFactory.durableWithDlx(StudioDisabledConsumer.QUEUE);
        }

        @Bean
        public Binding orderStudioDisabledBinding(Queue orderStudioDisabledQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(orderStudioDisabledQueue).to(exchange)
                    .with(StudioEventTopics.DISABLED);
        }

        @Bean
        public SimpleMessageListenerContainer orderStudioDisabledListener(
                ConnectionFactory connectionFactory, StudioDisabledConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(StudioDisabledConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
