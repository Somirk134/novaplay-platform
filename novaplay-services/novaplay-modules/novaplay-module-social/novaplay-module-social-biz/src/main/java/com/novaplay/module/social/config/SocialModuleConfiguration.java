package com.novaplay.module.social.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.social.domain.repository.*;
import com.novaplay.module.social.domain.service.*;
import com.novaplay.module.social.infrastructure.mq.FeedProjectionConsumer;
import com.novaplay.module.social.infrastructure.mq.SocialInboundConsumer;
import com.novaplay.module.social.infrastructure.support.SocialMqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.social")
@EnableScheduling
public class SocialModuleConfiguration {

    @Bean @Profile("!standalone") @ConditionalOnBean(PostRepository.class)
    public PostDomainService postDomainService(PostRepository repository) { return new PostDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(CommentRepository.class)
    public CommentDomainService commentDomainService(CommentRepository repository) { return new CommentDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(LikeRepository.class)
    public LikeDomainService likeDomainService(LikeRepository repository) { return new LikeDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(FavoriteRepository.class)
    public FavoriteDomainService favoriteDomainService(FavoriteRepository repository) { return new FavoriteDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(FollowRepository.class)
    public FollowDomainService followDomainService(FollowRepository repository) { return new FollowDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(TopicRepository.class)
    public TopicDomainService topicDomainService(TopicRepository repository) { return new TopicDomainService(repository); }

    @Configuration
    @Profile("!standalone")
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class SocialMqConfiguration {
        private Binding bind(Queue queue, String routingKey) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(queue).to(exchange).with(routingKey);
        }

        @Bean public Queue socialInboundQueue() { return QueueFactory.durableWithDlx(SocialInboundConsumer.QUEUE); }
        @Bean public Queue socialFeedProjectionQueue() { return QueueFactory.durableWithDlx(FeedProjectionConsumer.QUEUE); }
        @Bean public TopicExchange socialExchange() { return new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false); }

        @Bean public Binding socialUserDisabledBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "user.disabled"); }
        @Bean public Binding socialCompanionDisabledBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "companion.disabled"); }
        @Bean public Binding socialStudioDisabledBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "studio.disabled"); }
        @Bean public Binding socialReviewApprovedBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "governance.review.approved"); }
        @Bean public Binding socialHotUpdatedBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "search.hot.updated"); }

        @Bean public Binding feedPostPublishedBinding(Queue socialFeedProjectionQueue) {
            return BindingBuilder.bind(socialFeedProjectionQueue)
                    .to(new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false))
                    .with("social.post.published");
        }
        @Bean public Binding feedPostDeletedBinding(Queue socialFeedProjectionQueue) {
            return BindingBuilder.bind(socialFeedProjectionQueue)
                    .to(new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false))
                    .with("social.post.deleted");
        }
        @Bean public Binding feedCommentCreatedBinding(Queue socialFeedProjectionQueue) {
            return BindingBuilder.bind(socialFeedProjectionQueue)
                    .to(new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false))
                    .with("social.comment.created");
        }
        @Bean public Binding feedCommentDeletedBinding(Queue socialFeedProjectionQueue) {
            return BindingBuilder.bind(socialFeedProjectionQueue)
                    .to(new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false))
                    .with("social.comment.deleted");
        }
        @Bean public Binding feedLikeChangedBinding(Queue socialFeedProjectionQueue) {
            return BindingBuilder.bind(socialFeedProjectionQueue)
                    .to(new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false))
                    .with("social.like.changed");
        }
        @Bean public Binding feedFollowChangedBinding(Queue socialFeedProjectionQueue) {
            return BindingBuilder.bind(socialFeedProjectionQueue)
                    .to(new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false))
                    .with("social.follow.changed");
        }
    }
}
