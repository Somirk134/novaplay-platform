package com.novaplay.module.wallet.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.payment.api.event.PaymentEventTopics;
import com.novaplay.module.wallet.domain.repository.WalletRepository;
import com.novaplay.module.wallet.domain.service.WalletDomainService;
import com.novaplay.module.wallet.infrastructure.mq.*;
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
@ComponentScan(basePackages = "com.novaplay.module.wallet")
public class WalletModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock walletClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    @Profile("!standalone")
    @ConditionalOnBean(WalletRepository.class)
    public WalletDomainService walletDomainService(WalletRepository walletRepository,
                                                   com.novaplay.module.wallet.domain.repository.WithdrawRepository withdrawRepository,
                                                   com.novaplay.module.wallet.domain.repository.EscrowRepository escrowRepository) {
        return new WalletDomainService(walletRepository, withdrawRepository, escrowRepository);
    }

    @Configuration
    @Profile("!standalone")
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean({ConnectionFactory.class, WalletRepository.class})
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class WalletMqConfiguration {
        private SimpleMessageListenerContainer container(ConnectionFactory cf, Object consumer, String queue) {
            SimpleMessageListenerContainer c = new SimpleMessageListenerContainer(cf);
            c.setQueueNames(queue);
            c.setMessageListener((org.springframework.amqp.core.MessageListener) consumer);
            return c;
        }

        @Bean public Queue walletPaymentSuccessQueue() { return QueueFactory.durableWithDlx(PaymentSuccessConsumer.QUEUE); }
        @Bean public Binding walletPaymentSuccessBinding(Queue walletPaymentSuccessQueue) {
            return BindingBuilder.bind(walletPaymentSuccessQueue).to(new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false)).with(PaymentEventTopics.SUCCESS);
        }
        @Bean public SimpleMessageListenerContainer walletPaymentSuccessListener(ConnectionFactory cf, PaymentSuccessConsumer consumer) { return container(cf, consumer, PaymentSuccessConsumer.QUEUE); }

        @Bean public Queue walletRefundSuccessQueue() { return QueueFactory.durableWithDlx(RefundSuccessConsumer.QUEUE); }
        @Bean public Binding walletRefundSuccessBinding(Queue walletRefundSuccessQueue) {
            return BindingBuilder.bind(walletRefundSuccessQueue).to(new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false)).with(PaymentEventTopics.REFUND_SUCCESS);
        }
        @Bean public SimpleMessageListenerContainer walletRefundSuccessListener(ConnectionFactory cf, RefundSuccessConsumer consumer) { return container(cf, consumer, RefundSuccessConsumer.QUEUE); }

        @Bean public Queue walletOrderCompletedQueue() { return QueueFactory.durableWithDlx(OrderCompletedConsumer.QUEUE); }
        @Bean public Binding walletOrderCompletedBinding(Queue walletOrderCompletedQueue) {
            return BindingBuilder.bind(walletOrderCompletedQueue).to(new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false)).with(OrderEventTopics.COMPLETED);
        }
        @Bean public SimpleMessageListenerContainer walletOrderCompletedListener(ConnectionFactory cf, OrderCompletedConsumer consumer) { return container(cf, consumer, OrderCompletedConsumer.QUEUE); }

        @Bean public Queue walletOrderRefundQueue() { return QueueFactory.durableWithDlx(OrderRefundConsumer.QUEUE); }
        @Bean public Binding walletOrderRefundBinding(Queue walletOrderRefundQueue) {
            return BindingBuilder.bind(walletOrderRefundQueue).to(new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false)).with(OrderEventTopics.REFUND_SUCCESS);
        }
        @Bean public SimpleMessageListenerContainer walletOrderRefundListener(ConnectionFactory cf, OrderRefundConsumer consumer) { return container(cf, consumer, OrderRefundConsumer.QUEUE); }
    }
}
