package com.novaplay.module.governance.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.governance.api.event.ReviewEventTopics;
import com.novaplay.module.governance.domain.event.ReviewApprovedEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewEventRelayTest {

    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private ReviewEventRelay relay;

    @Test
    @DisplayName("relays ReviewApprovedEvent and legacy SUBMITTED")
    void relayApproved() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        relay.on(new ReviewApprovedEvent(1L, 20L, BigDecimal.valueOf(5)));
        verify(mqPublisher).publishDomainEvent(eq(ReviewEventTopics.APPROVED), org.mockito.ArgumentMatchers.any());
        verify(mqPublisher).publishDomainEvent(eq(ReviewEventTopics.SUBMITTED), org.mockito.ArgumentMatchers.any());
    }
}
