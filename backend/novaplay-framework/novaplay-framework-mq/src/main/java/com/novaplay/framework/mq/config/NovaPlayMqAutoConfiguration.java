package com.novaplay.framework.mq.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.framework.mq.publisher.RabbitMqPublisher;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;

/**
 * RabbitMQ auto configuration.
 */
@AutoConfiguration(after = RabbitAutoConfiguration.class)
@ConditionalOnBean(RabbitTemplate.class)
public class NovaPlayMqAutoConfiguration {

    @Bean
    public TopicExchange domainEventsExchange() {
        return new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public MqPublisher mqPublisher(org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate) {
        return new RabbitMqPublisher(rabbitTemplate);
    }
}
