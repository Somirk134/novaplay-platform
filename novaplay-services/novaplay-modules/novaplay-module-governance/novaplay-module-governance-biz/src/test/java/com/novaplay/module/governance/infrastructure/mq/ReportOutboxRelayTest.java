package com.novaplay.module.governance.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportOutboxRelayTest {

    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private ReportOutboxRelay relay;

    private GovOutboxEvent pendingEvent() {
        return GovOutboxEvent.builder()
                .eventId("e1").eventType("ReportCreated")
                .routingKey("governance.report.created")
                .payloadJson("{}").status(GovOutboxStatus.PENDING).retryCount(0).build();
    }

    @Test void relaySuccess() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        GovOutboxEvent event = pendingEvent();
        assertTrue(relay.relay(event));
        assertEquals(GovOutboxStatus.SENT, event.getStatus());
        verify(mqPublisher).publishDomainEvent(eq("governance.report.created"), any());
    }

    @Test void relayNoPublisher() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(null);
        assertFalse(relay.relay(pendingEvent()));
    }

    @Test void relayFailureIncrementsRetry() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        doThrow(new RuntimeException("mq down")).when(mqPublisher).publishDomainEvent(anyString(), any());
        GovOutboxEvent event = pendingEvent();
        assertFalse(relay.relay(event));
        assertEquals(1, event.getRetryCount());
    }
}
