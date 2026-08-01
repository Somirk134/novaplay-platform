package com.novaplay.module.marketing.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.marketing.domain.enums.OutboxStatus;
import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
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
class MarketingOutboxRelayTest {

    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private MarketingOutboxRelay relay;

    private MarketingOutboxEvent pendingEvent() {
        return MarketingOutboxEvent.builder()
                .eventId("e1").eventType("CouponClaimed").routingKey("marketing.coupon.claimed")
                .payload("{}").status(OutboxStatus.PENDING).retryCount(0).build();
    }

    @Test void relaySuccess() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        MarketingOutboxEvent event = pendingEvent();
        assertTrue(relay.relay(event));
        assertEquals(OutboxStatus.SENT, event.getStatus());
        verify(mqPublisher).publish(anyString(), eq("marketing.coupon.claimed"), any());
    }

    @Test void relayNoPublisher() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(null);
        assertFalse(relay.relay(pendingEvent()));
    }

    @Test void relayFailureIncrementsRetry() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        doThrow(new RuntimeException("mq down")).when(mqPublisher).publish(anyString(), anyString(), any());
        MarketingOutboxEvent event = pendingEvent();
        assertFalse(relay.relay(event));
        assertEquals(OutboxStatus.PENDING, event.getStatus());
        assertEquals(1, event.getRetryCount());
        MarketingOutboxEvent dlqEvent = MarketingOutboxEvent.builder()
                .eventId("e2").eventType("CouponClaimed").routingKey("marketing.coupon.claimed")
                .payload("{}").status(OutboxStatus.PENDING).retryCount(2).build();
        assertFalse(relay.relay(dlqEvent));
        assertTrue(dlqEvent.getLastError().contains("DLQ"));
    }
}
