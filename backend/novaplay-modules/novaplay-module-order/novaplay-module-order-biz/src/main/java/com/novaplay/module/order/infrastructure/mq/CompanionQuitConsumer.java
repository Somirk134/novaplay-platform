package com.novaplay.module.order.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.order.application.service.OrderApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderCompanionQuitConsumer")
public class CompanionQuitConsumer extends AbstractEventConsumer<CompanionQuitConsumer.Payload> {

    public static final String QUEUE = "order.companion.quit.queue";

    private final OrderApplicationService applicationService;

    public CompanionQuitConsumer(OrderApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getCompanionId() == null) {
            log.warn("CompanionQuitConsumer received empty payload");
            return;
        }
        applicationService.onCompanionQuit(payload.getCompanionId());
    }

    @Data
    public static class Payload {
        private Long companionId;
        private Long studioId;
    }
}
