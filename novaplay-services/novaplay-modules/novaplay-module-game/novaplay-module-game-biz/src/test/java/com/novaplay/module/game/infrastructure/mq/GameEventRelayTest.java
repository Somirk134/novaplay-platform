package com.novaplay.module.game.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.game.api.event.GameEventTopics;
import com.novaplay.module.game.domain.event.GameCreatedEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameEventRelayTest {

    @Mock
    private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock
    private MqPublisher mqPublisher;

    @InjectMocks
    private GameEventRelay relay;

    @Test
    @DisplayName("relays GameCreatedEvent to MQ")
    void relayCreated() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        relay.on(new GameCreatedEvent(1L, "lol", "英雄联盟"));
        verify(mqPublisher).publishDomainEvent(eq(GameEventTopics.GAME_CREATED), org.mockito.ArgumentMatchers.any());
    }
}
