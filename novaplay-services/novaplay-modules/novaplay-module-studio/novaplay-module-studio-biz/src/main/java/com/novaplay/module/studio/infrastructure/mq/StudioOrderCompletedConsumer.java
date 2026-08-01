package com.novaplay.module.studio.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.studio.application.service.StudioStatisticsApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("studioOrderCompletedConsumer")
public class StudioOrderCompletedConsumer extends AbstractEventConsumer<StudioOrderCompletedConsumer.Payload> {

    public static final String QUEUE = "studio.order.completed.queue";

    private final StudioStatisticsApplicationService statisticsApplicationService;

    public StudioOrderCompletedConsumer(StudioStatisticsApplicationService statisticsApplicationService) {
        super(Payload.class);
        this.statisticsApplicationService = statisticsApplicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getStudioId() == null) {
            log.warn("StudioOrderCompletedConsumer received empty payload");
            return;
        }
        long income = payload.getIncome() == null ? 0L : payload.getIncome();
        statisticsApplicationService.recordOrderCompleted(payload.getStudioId(), income);
    }

    @Data
    public static class Payload {
        private Long studioId;
        private Long orderId;
        private Long income;
    }
}
