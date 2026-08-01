package com.novaplay.module.companion.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.companion.domain.event.CompanionApprovedEvent;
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
class CompanionEventRelayTest {

    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private CompanionEventRelay relay;

    @Test
    @DisplayName("relays CompanionApprovedEvent to MQ")
    void relayApproved() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        relay.on(new CompanionApprovedEvent(1L, 100L));
        verify(mqPublisher).publishDomainEvent(eq(CompanionEventTopics.CERTIFIED), org.mockito.ArgumentMatchers.any());
    }
}
