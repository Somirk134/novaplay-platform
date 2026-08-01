package com.novaplay.module.operation.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.operation.application.service.OperationInboundApplicationService;
import com.novaplay.module.operation.infrastructure.support.OperationMqConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component("operationInboundConsumer")
@Profile("!standalone")
public class OperationInboundConsumer extends AbstractEventConsumer<OperationInboundConsumer.Payload> {
    public static final String QUEUE = OperationMqConstants.INBOUND_QUEUE;

    private final OperationInboundApplicationService inboundService;

    public OperationInboundConsumer(OperationInboundApplicationService inboundService) {
        super(Payload.class);
        this.inboundService = inboundService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        if (envelope.getPayload() == null) {
            log.warn("OperationInboundConsumer received empty payload, eventId={}", envelope.getEventId());
            return;
        }
        inboundService.handleInbound(envelope.getEventType(), envelope.getEventId(), envelope.getPayload());
    }

    @Data
    public static class Payload {
        private Long orderId;
        private Long userId;
        private Long campaignId;
        private String campaignCode;
        private Long reviewId;
        private String keyword;
        private Long paymentId;
    }
}
