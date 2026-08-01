package com.novaplay.module.social.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.module.social.application.service.SocialInboundApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SocialInboundConsumerTest {

    @Mock private SocialInboundApplicationService inboundService;
    @InjectMocks private SocialInboundConsumer consumer;

    @Test void handleEvent() {
        EventEnvelope<SocialInboundConsumer.Payload> empty = new EventEnvelope<>();
        empty.setEventId("e1");
        consumer.handleEvent(empty);
        verifyNoInteractions(inboundService);

        SocialInboundConsumer.Payload payload = new SocialInboundConsumer.Payload();
        payload.setUserId(1L);
        payload.setPostId(10L);
        EventEnvelope<SocialInboundConsumer.Payload> envelope = new EventEnvelope<>();
        envelope.setEventId("e2");
        envelope.setEventType("user.disabled");
        envelope.setPayload(payload);
        consumer.handleEvent(envelope);
        verify(inboundService).handleInbound(eq("user.disabled"), eq("e2"), anyMap());
    }
}
