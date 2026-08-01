package com.novaplay.module.companion.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.companion.application.service.CompanionStatisticsApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderCompletedConsumer extends AbstractEventConsumer<OrderCompletedConsumer.Payload> {

    public static final String QUEUE = "companion.order.completed.queue";

    private final CompanionStatisticsApplicationService statisticsApplicationService;

    public OrderCompletedConsumer(CompanionStatisticsApplicationService statisticsApplicationService) {
        super(Payload.class);
        this.statisticsApplicationService = statisticsApplicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getCompanionId() == null) {
            log.warn("OrderCompletedConsumer received empty payload");
            return;
        }
        long income = payload.getIncome() == null ? 0L : payload.getIncome();
        statisticsApplicationService.recordOrderCompleted(payload.getCompanionId(), income);
    }

    @Data
    public static class Payload {
        private Long companionId;
        private Long userId;
        private Long applyId;
        private Long orderId;
        private Long income;
        private String status;
        private String reason;
    }
}
