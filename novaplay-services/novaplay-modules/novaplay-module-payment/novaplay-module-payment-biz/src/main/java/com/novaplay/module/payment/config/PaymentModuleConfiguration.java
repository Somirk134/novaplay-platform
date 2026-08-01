package com.novaplay.module.payment.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.domain.repository.RefundRepository;
import com.novaplay.module.payment.domain.service.PaymentDomainService;
import com.novaplay.module.payment.infrastructure.mq.OrderCancelledConsumer;
import com.novaplay.module.payment.infrastructure.mq.OrderCreatedConsumer;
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

import java.time.Clock;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.payment")
public class PaymentModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock paymentClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    @Profile("!standalone")
    @ConditionalOnBean(PaymentRepository.class)
    public PaymentDomainService paymentDomainService(PaymentRepository paymentRepository,
                                                     RefundRepository refundRepository) {
        return new PaymentDomainService(paymentRepository, refundRepository);
    }

    @Configuration
    @Profile("!standalone")
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean({ConnectionFactory.class, PaymentRepository.class})
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class PaymentMqConfiguration {

        @Bean
        public Queue paymentOrderCreatedQueue() {
            return QueueFactory.durableWithDlx(OrderCreatedConsumer.QUEUE);
        }

        @Bean
        public Binding paymentOrderCreatedBinding(Queue paymentOrderCreatedQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(paymentOrderCreatedQueue).to(exchange)
                    .with(OrderEventTopics.CREATED);
        }

        @Bean
        public SimpleMessageListenerContainer paymentOrderCreatedListener(
                ConnectionFactory connectionFactory, OrderCreatedConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(OrderCreatedConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }

        @Bean
        public Queue paymentOrderCancelledQueue() {
            return QueueFactory.durableWithDlx(OrderCancelledConsumer.QUEUE);
        }

        @Bean
        public Binding paymentOrderCancelledBinding(Queue paymentOrderCancelledQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(paymentOrderCancelledQueue).to(exchange)
                    .with(OrderEventTopics.CANCELLED);
        }

        @Bean
        public SimpleMessageListenerContainer paymentOrderCancelledListener(
                ConnectionFactory connectionFactory, OrderCancelledConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(OrderCancelledConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
