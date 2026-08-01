package com.novaplay.module.governance.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.governance.application.service.ReviewStatisticsApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("governanceReviewStatisticsConsumer")
public class ReviewStatisticsConsumer extends AbstractEventConsumer<ReviewStatisticsConsumer.Payload> {

    public static final String QUEUE = "governance.review.statistics.queue";
    public static final String ROUTING_KEY_APPROVED = "governance.review.approved";
    public static final String ROUTING_KEY_DELETED = "governance.review.deleted";
    public static final String ROUTING_KEY_LIKED = "governance.review.liked";

    private final ReviewStatisticsApplicationService statisticsService;

    public ReviewStatisticsConsumer(ReviewStatisticsApplicationService statisticsService) {
        super(Payload.class);
        this.statisticsService = statisticsService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getReviewId() == null) {
            log.warn("ReviewStatisticsConsumer received empty payload");
            return;
        }
        statisticsService.recalculate(payload.getReviewId(), payload.getCompanionId(),
                payload.getStudioId(), envelope.getEventType());
    }

    @Data
    public static class Payload {
        private Long reviewId;
        private Long companionId;
        private Long studioId;
        private Long userId;
        private Boolean liked;
        private Integer likeCount;
    }
}
