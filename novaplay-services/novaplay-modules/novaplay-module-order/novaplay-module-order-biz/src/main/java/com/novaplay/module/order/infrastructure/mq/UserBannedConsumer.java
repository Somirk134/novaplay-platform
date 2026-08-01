package com.novaplay.module.order.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.order.application.service.OrderApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderUserBannedConsumer")
public class UserBannedConsumer extends AbstractEventConsumer<UserBannedConsumer.Payload> {

    public static final String QUEUE = "order.user.banned.queue";

    private final OrderApplicationService applicationService;

    public UserBannedConsumer(OrderApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getUserId() == null) {
            log.warn("UserBannedConsumer received empty payload");
            return;
        }
        applicationService.onUserBanned(payload.getUserId());
    }

    @Data
    public static class Payload {
        private Long userId;
    }
}
