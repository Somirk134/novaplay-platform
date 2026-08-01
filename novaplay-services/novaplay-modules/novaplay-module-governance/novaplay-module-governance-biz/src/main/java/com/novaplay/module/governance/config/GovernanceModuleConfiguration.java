package com.novaplay.module.governance.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.governance.api.event.ReviewEventTopics;
import com.novaplay.module.governance.domain.gateway.*;
import com.novaplay.module.governance.domain.repository.ReviewRepository;
import com.novaplay.module.governance.domain.repository.ReportRepository;
import com.novaplay.module.governance.domain.service.ReportDomainService;
import com.novaplay.module.governance.domain.service.ReviewDomainService;
import com.novaplay.module.governance.infrastructure.mq.ReviewStatisticsConsumer;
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
@ComponentScan(basePackages = "com.novaplay.module.governance")
public class GovernanceModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock governanceClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public ReportDomainService reportDomainService(ReportRepository reportRepository) {
        return new ReportDomainService(reportRepository);
    }

    @Bean
    public ReviewDomainService reviewDomainService(
            ReviewRepository reviewRepository,
            OrderGateway orderGateway,
            UserGateway userGateway,
            CompanionGateway companionGateway,
            StudioGateway studioGateway,
            Clock clock) {
        return new ReviewDomainService(reviewRepository, orderGateway, userGateway,
                companionGateway, studioGateway, clock);
    }

    @Configuration
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class GovernanceMqConfiguration {

        @Bean
        public Queue governanceReviewStatisticsQueue() {
            return QueueFactory.durableWithDlx(ReviewStatisticsConsumer.QUEUE);
        }

        @Bean
        public Binding governanceReviewStatisticsApprovedBinding(Queue governanceReviewStatisticsQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(governanceReviewStatisticsQueue).to(exchange)
                    .with(ReviewEventTopics.APPROVED);
        }

        @Bean
        public Binding governanceReviewStatisticsDeletedBinding(Queue governanceReviewStatisticsQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(governanceReviewStatisticsQueue).to(exchange)
                    .with(ReviewEventTopics.DELETED);
        }

        @Bean
        public Binding governanceReviewStatisticsLikedBinding(Queue governanceReviewStatisticsQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(governanceReviewStatisticsQueue).to(exchange)
                    .with(ReviewEventTopics.LIKED);
        }

        @Bean
        public SimpleMessageListenerContainer governanceReviewStatisticsListener(
                ConnectionFactory connectionFactory, ReviewStatisticsConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(ReviewStatisticsConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
