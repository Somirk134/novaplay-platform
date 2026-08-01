package com.novaplay.module.marketing.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.module.marketing.application.service.MarketingInboundApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarketingInboundConsumerTest {

    @Mock private MarketingInboundApplicationService inboundService;
    @InjectMocks private MarketingInboundConsumer consumer;

    @Test void handleEvent() {
        EventEnvelope<MarketingInboundConsumer.Payload> empty = new EventEnvelope<>();
        empty.setEventId("e1");
        consumer.handleEvent(empty);
        verifyNoInteractions(inboundService);

        MarketingInboundConsumer.Payload payload = new MarketingInboundConsumer.Payload();
        payload.setUserId(1L);
        payload.setOrderId(10L);
        payload.setInviteCode("INV001");
        EventEnvelope<MarketingInboundConsumer.Payload> envelope = new EventEnvelope<>();
        envelope.setEventId("e2");
        envelope.setEventType("order.completed");
        envelope.setPayload(payload);
        consumer.handleEvent(envelope);
        verify(inboundService).handleInbound(eq("order.completed"), eq("e2"), anyMap());
    }
}
