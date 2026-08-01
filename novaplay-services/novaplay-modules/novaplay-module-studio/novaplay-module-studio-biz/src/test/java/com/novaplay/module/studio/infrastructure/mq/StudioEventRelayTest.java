package com.novaplay.module.studio.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.studio.api.event.StudioEventTopics;
import com.novaplay.module.studio.domain.event.StudioApprovedEvent;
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
class StudioEventRelayTest {

    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private StudioEventRelay relay;

    @Test
    @DisplayName("relays StudioApprovedEvent to MQ")
    void relayApproved() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        relay.on(new StudioApprovedEvent(1L, 100L));
        verify(mqPublisher).publishDomainEvent(eq(StudioEventTopics.APPROVED), org.mockito.ArgumentMatchers.any());
    }
}
