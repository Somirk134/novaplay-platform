package com.novaplay.module.user.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.user.api.event.UserEventTopics;
import com.novaplay.module.user.domain.event.CreditChangedEvent;
import com.novaplay.module.user.domain.event.LevelUpgradedEvent;
import com.novaplay.module.user.domain.event.RealNameAppliedEvent;
import com.novaplay.module.user.domain.event.RealNameApprovedEvent;
import com.novaplay.module.user.domain.event.RealNameRejectedEvent;
import com.novaplay.module.user.domain.event.UserDeactivatedEvent;
import com.novaplay.module.user.domain.event.UserFollowedEvent;
import com.novaplay.module.user.domain.event.UserRegisteredEvent;
import com.novaplay.module.user.domain.event.UserUnfollowedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Relays in-process user domain events to the unified MQ exchange so
 * other domains (companion, marketing, notification...) can consume
 * them asynchronously.
 *
 * <p>{@link MqPublisher} is conditional on RabbitMQ being configured;
 * when absent the relay degrades to a debug log without failing the
 * business transaction.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(UserRegisteredEvent event) {
        relay(UserEventTopics.USER_REGISTERED, event.getEventType(), event);
    }

    @EventListener
    public void on(RealNameAppliedEvent event) {
        relay(UserEventTopics.REAL_NAME_APPLIED, event.getEventType(), event);
    }

    @EventListener
    public void on(RealNameApprovedEvent event) {
        relay(UserEventTopics.REAL_NAME_APPROVED, event.getEventType(), event);
    }

    @EventListener
    public void on(RealNameRejectedEvent event) {
        relay(UserEventTopics.REAL_NAME_REJECTED, event.getEventType(), event);
    }

    @EventListener
    public void on(CreditChangedEvent event) {
        relay(UserEventTopics.CREDIT_CHANGED, event.getEventType(), event);
    }

    @EventListener
    public void on(LevelUpgradedEvent event) {
        relay(UserEventTopics.LEVEL_UPGRADED, event.getEventType(), event);
    }

    @EventListener
    public void on(UserFollowedEvent event) {
        relay(UserEventTopics.USER_FOLLOWED, event.getEventType(), event);
    }

    @EventListener
    public void on(UserUnfollowedEvent event) {
        relay(UserEventTopics.USER_UNFOLLOWED, event.getEventType(), event);
    }

    @EventListener
    public void on(UserDeactivatedEvent event) {
        relay(UserEventTopics.USER_DEACTIVATED, event.getEventType(), event);
    }

    private void relay(String routingKey, String eventType, Object payload) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip relaying {} -> {}", eventType, routingKey);
            return;
        }
        try {
            publisher.publishDomainEvent(routingKey, EventEnvelope.of(eventType, payload));
        } catch (Exception ex) {
            // Relay must never break the business transaction.
            log.error("Failed to relay {} to {}", eventType, routingKey, ex);
        }
    }
}
