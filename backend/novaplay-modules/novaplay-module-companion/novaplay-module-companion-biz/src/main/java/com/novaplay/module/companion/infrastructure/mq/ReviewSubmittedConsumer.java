package com.novaplay.module.companion.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.companion.application.service.CompanionStatisticsApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class ReviewSubmittedConsumer extends AbstractEventConsumer<ReviewSubmittedConsumer.Payload> {

    public static final String QUEUE = "companion.review.submitted.queue";

    private final CompanionStatisticsApplicationService statisticsApplicationService;

    public ReviewSubmittedConsumer(CompanionStatisticsApplicationService statisticsApplicationService) {
        super(Payload.class);
        this.statisticsApplicationService = statisticsApplicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getCompanionId() == null || payload.getRating() == null) {
            log.warn("ReviewSubmittedConsumer received empty payload");
            return;
        }
        statisticsApplicationService.recordReview(payload.getCompanionId(),
                BigDecimal.valueOf(payload.getRating()));
    }

    @Data
    public static class Payload {
        private Long companionId;
        private Long userId;
        private Long applyId;
        private Long orderId;
        private Double rating;
        private String status;
        private String reason;
    }
}
