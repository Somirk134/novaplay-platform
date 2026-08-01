package com.novaplay.module.operation.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.module.operation.application.service.OperationInboundApplicationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OperationInboundConsumerTest {
    @Mock private OperationInboundApplicationService inboundService;
    private OperationInboundConsumer consumer;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { consumer = new OperationInboundConsumer(inboundService); }

    @Test
    @DisplayName("handleEvent delegates to inbound service")
    void handle() {
        OperationInboundConsumer.Payload payload = new OperationInboundConsumer.Payload();
        payload.setOrderId(1L);
        EventEnvelope<OperationInboundConsumer.Payload> envelope = new EventEnvelope<>();
        envelope.setEventType("order.completed");
        envelope.setEventId("evt-1");
        envelope.setPayload(payload);
        consumer.handleEvent(envelope);
        verify(inboundService).handleInbound("order.completed", "evt-1", payload);
    }
}
