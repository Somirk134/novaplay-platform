package com.novaplay.framework.mq.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.framework.mq.publisher.RabbitMqPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * RabbitMQ auto configuration: domain event exchange, dead letter
 * infrastructure, publish confirm/return logging and the unified
 * publisher. Consumer retry is reserved via
 * {@code spring.rabbitmq.listener.simple.retry.*} properties.
 */
@Slf4j
@AutoConfiguration(after = RabbitAutoConfiguration.class)
@ConditionalOnBean(RabbitTemplate.class)
public class NovaPlayMqAutoConfiguration {

    @Bean
    public TopicExchange domainEventsExchange() {
        return new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange deadLetterExchange() {
        return new TopicExchange(MqConstants.DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(MqConstants.DEAD_LETTER_QUEUE).build();
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue())
                .to(deadLetterExchange())
                .with(MqConstants.DEAD_LETTER_ROUTING_KEY);
    }

    @Bean
    @ConditionalOnMissingBean
    public MqPublisher mqPublisher(RabbitTemplate rabbitTemplate) {
        registerCallbacks(rabbitTemplate);
        return new RabbitMqPublisher(rabbitTemplate);
    }

    /**
     * Log unacked confirms and returned messages; active only when
     * {@code spring.rabbitmq.publisher-confirm-type/publisher-returns}
     * are enabled.
     */
    private void registerCallbacks(RabbitTemplate rabbitTemplate) {
        if (!(rabbitTemplate.getConnectionFactory() instanceof CachingConnectionFactory factory)) {
            return;
        }
        if (factory.isPublisherConfirms()) {
            rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
                if (!ack) {
                    log.error("Message not confirmed by broker: correlation={}, cause={}", correlationData, cause);
                }
            });
        }
        if (factory.isPublisherReturns()) {
            rabbitTemplate.setMandatory(true);
            rabbitTemplate.setReturnsCallback(returned ->
                    log.error("Message returned: exchange={}, routingKey={}, replyText={}",
                            returned.getExchange(), returned.getRoutingKey(), returned.getReplyText()));
        }
    }
}
