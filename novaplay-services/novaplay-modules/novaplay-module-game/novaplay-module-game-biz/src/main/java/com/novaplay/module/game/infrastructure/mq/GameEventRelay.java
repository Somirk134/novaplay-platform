package com.novaplay.module.game.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.game.api.event.GameEventTopics;
import com.novaplay.module.game.domain.event.AreaCreatedEvent;
import com.novaplay.module.game.domain.event.GameCreatedEvent;
import com.novaplay.module.game.domain.event.GameDisabledEvent;
import com.novaplay.module.game.domain.event.GameEnabledEvent;
import com.novaplay.module.game.domain.event.GameUpdatedEvent;
import com.novaplay.module.game.domain.event.HeroCreatedEvent;
import com.novaplay.module.game.domain.event.RankCreatedEvent;
import com.novaplay.module.game.domain.event.TagCreatedEvent;
import com.novaplay.module.game.domain.event.VersionPublishedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(GameCreatedEvent event) {
        relay(GameEventTopics.GAME_CREATED, event.getEventType(), event);
    }

    @EventListener
    public void on(GameEnabledEvent event) {
        relay(GameEventTopics.GAME_ENABLED, event.getEventType(), event);
    }

    @EventListener
    public void on(GameDisabledEvent event) {
        relay(GameEventTopics.GAME_DISABLED, event.getEventType(), event);
    }

    @EventListener
    public void on(GameUpdatedEvent event) {
        relay(GameEventTopics.GAME_UPDATED, event.getEventType(), event);
    }

    @EventListener
    public void on(AreaCreatedEvent event) {
        relay(GameEventTopics.AREA_CREATED, event.getEventType(), event);
    }

    @EventListener
    public void on(RankCreatedEvent event) {
        relay(GameEventTopics.RANK_CREATED, event.getEventType(), event);
    }

    @EventListener
    public void on(HeroCreatedEvent event) {
        relay(GameEventTopics.HERO_CREATED, event.getEventType(), event);
    }

    @EventListener
    public void on(TagCreatedEvent event) {
        relay(GameEventTopics.TAG_CREATED, event.getEventType(), event);
    }

    @EventListener
    public void on(VersionPublishedEvent event) {
        relay(GameEventTopics.VERSION_PUBLISHED, event.getEventType(), event);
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
            log.error("Failed to relay {} to {}", eventType, routingKey, ex);
        }
    }
}
