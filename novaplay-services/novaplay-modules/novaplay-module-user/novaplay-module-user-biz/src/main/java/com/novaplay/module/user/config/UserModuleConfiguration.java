package com.novaplay.module.user.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.auth.api.event.AuthEventTopics;
import com.novaplay.module.user.domain.gateway.BlacklistGateway;
import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import com.novaplay.module.user.domain.service.CreditPolicy;
import com.novaplay.module.user.domain.service.FollowDomainService;
import com.novaplay.module.user.domain.service.GrowthPolicy;
import com.novaplay.module.user.domain.gateway.SecurityPasswordHasher;
import com.novaplay.module.user.domain.service.SecurityDomainService;
import com.novaplay.module.user.domain.service.SecurityPasswordPolicy;
import com.novaplay.module.user.infrastructure.mq.AccountRegisteredConsumer;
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
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * user module Spring configuration: registers the framework-agnostic
 * domain services (plain classes, no Spring annotations) and, when
 * RabbitMQ is configured, the queue / binding / listener container for
 * the identity domain's AccountRegistered event.
 */
@Configuration
public class UserModuleConfiguration {

    /**
     * Injectable clock so every time-dependent use case is testable;
     * shared with other modules through {@code @ConditionalOnMissingBean}.
     */
    @Bean
    @ConditionalOnMissingBean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public GrowthPolicy growthPolicy() {
        return new GrowthPolicy();
    }

    @Bean
    public CreditPolicy creditPolicy() {
        return new CreditPolicy();
    }

    @Bean
    public FollowDomainService followDomainService(FollowRelationGateway followRelationGateway,
                                                   BlacklistGateway blacklistGateway) {
        return new FollowDomainService(followRelationGateway, blacklistGateway);
    }

    @Bean
    public SecurityPasswordPolicy securityPasswordPolicy() {
        return new SecurityPasswordPolicy();
    }

    @Bean
    public SecurityDomainService securityDomainService(SecurityPasswordHasher securityPasswordHasher) {
        return new SecurityDomainService(securityPasswordHasher);
    }

    /**
     * MQ wiring, active only when a RabbitMQ broker is configured
     * ({@code spring.rabbitmq.host}); without it the module degrades to
     * in-process events just like the event relay.
     */
    @Configuration
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class UserMqConfiguration {

        @Bean
        public Queue userAccountRegisteredQueue() {
            return QueueFactory.durableWithDlx(AccountRegisteredConsumer.QUEUE);
        }

        @Bean
        public Binding userAccountRegisteredBinding(Queue userAccountRegisteredQueue) {
            // Re-declaring the durable exchange is idempotent; avoids a
            // hard dependency on the auto-configuration bean order.
            TopicExchange exchange =
                    new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(userAccountRegisteredQueue)
                    .to(exchange)
                    .with(AuthEventTopics.ACCOUNT_REGISTERED);
        }

        /**
         * {@link AccountRegisteredConsumer} is a plain
         * {@code MessageListener}; it must be mounted on its queue
         * explicitly.
         */
        @Bean
        public SimpleMessageListenerContainer userAccountRegisteredListenerContainer(
                ConnectionFactory connectionFactory,
                AccountRegisteredConsumer accountRegisteredConsumer) {
            SimpleMessageListenerContainer container =
                    new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(AccountRegisteredConsumer.QUEUE);
            container.setMessageListener(accountRegisteredConsumer);
            return container;
        }
    }
}
