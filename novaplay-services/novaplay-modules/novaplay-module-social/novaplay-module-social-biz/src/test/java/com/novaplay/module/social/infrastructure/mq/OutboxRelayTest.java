package com.novaplay.module.social.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.social.domain.enums.OutboxStatus;
import com.novaplay.module.social.domain.model.SocialOutboxEvent;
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
class OutboxRelayTest {

    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private OutboxRelay relay;

    private SocialOutboxEvent pendingEvent() {
        return SocialOutboxEvent.builder()
                .eventId("e1").eventType("PostCreated").routingKey("social.post.created")
                .payloadJson("{}").status(OutboxStatus.PENDING).retryCount(0).build();
    }

    @Test void relaySuccess() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        SocialOutboxEvent event = pendingEvent();
        assertTrue(relay.relay(event));
        assertEquals(OutboxStatus.SENT, event.getStatus());
        verify(mqPublisher).publish(anyString(), eq("social.post.created"), any());
    }

    @Test void relayNoPublisher() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(null);
        assertFalse(relay.relay(pendingEvent()));
    }

    @Test void relayFailureIncrementsRetry() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        doThrow(new RuntimeException("mq down")).when(mqPublisher).publish(anyString(), anyString(), any());
        SocialOutboxEvent event = pendingEvent();
        assertFalse(relay.relay(event));
        assertEquals(OutboxStatus.FAILED, event.getStatus());
        assertEquals(1, event.getRetryCount());
        SocialOutboxEvent dlqEvent = SocialOutboxEvent.builder()
                .eventId("e2").eventType("PostCreated").routingKey("social.post.created")
                .payloadJson("{}").status(OutboxStatus.PENDING).retryCount(2).build();
        assertFalse(relay.relay(dlqEvent));
        assertTrue(dlqEvent.getLastError().contains("DLQ"));
    }
}
