package com.novaplay.module.auth.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.auth.api.event.AuthEventTopics;
import com.novaplay.module.auth.domain.event.AccountLockedEvent;
import com.novaplay.module.auth.domain.event.AccountRegisteredEvent;
import com.novaplay.module.auth.domain.event.LoginFailedEvent;
import com.novaplay.module.auth.domain.event.LoginSucceededEvent;
import com.novaplay.module.auth.domain.event.PasswordChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Relays in-process domain events to the unified MQ exchange so other
 * domains (risk, notification...) can consume them asynchronously.
 *
 * <p>{@link MqPublisher} is conditional on RabbitMQ being configured;
 * when absent the relay degrades to a debug log without failing the
 * business transaction.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(LoginSucceededEvent event) {
        relay(AuthEventTopics.LOGIN_SUCCEEDED, event.getEventType(), event);
    }

    @EventListener
    public void on(LoginFailedEvent event) {
        relay(AuthEventTopics.LOGIN_FAILED, event.getEventType(), event);
    }

    @EventListener
    public void on(PasswordChangedEvent event) {
        relay(AuthEventTopics.PASSWORD_CHANGED, event.getEventType(), event);
    }

    @EventListener
    public void on(AccountLockedEvent event) {
        relay(AuthEventTopics.ACCOUNT_LOCKED, event.getEventType(), event);
    }

    @EventListener
    public void on(AccountRegisteredEvent event) {
        relay(AuthEventTopics.ACCOUNT_REGISTERED, event.getEventType(), event);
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
            // Relay must never break the login/password transaction.
            log.error("Failed to relay {} to {}", eventType, routingKey, ex);
        }
    }
}
