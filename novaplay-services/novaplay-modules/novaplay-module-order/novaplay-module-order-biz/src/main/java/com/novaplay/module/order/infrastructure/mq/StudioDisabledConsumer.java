package com.novaplay.module.order.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.order.application.service.OrderApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderStudioDisabledConsumer")
public class StudioDisabledConsumer extends AbstractEventConsumer<StudioDisabledConsumer.Payload> {

    public static final String QUEUE = "order.studio.disabled.queue";

    private final OrderApplicationService applicationService;

    public StudioDisabledConsumer(OrderApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getStudioId() == null) {
            log.warn("StudioDisabledConsumer received empty payload");
            return;
        }
        applicationService.onStudioDisabled(payload.getStudioId());
    }

    @Data
    public static class Payload {
        private Long studioId;
    }
}
