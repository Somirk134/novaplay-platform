package com.novaplay.module.governance.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.governance.api.event.ReviewEventTopics;
import com.novaplay.module.governance.domain.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(ReviewCreatedEvent e) { relay(ReviewEventTopics.CREATED, e); }

    @EventListener
    public void on(ReviewUpdatedEvent e) { relay(ReviewEventTopics.UPDATED, e); }

    @EventListener
    public void on(ReviewDeletedEvent e) { relay(ReviewEventTopics.DELETED, e); }

    @EventListener
    public void on(ReviewLikedEvent e) { relay(ReviewEventTopics.LIKED, e); }

    @EventListener
    public void on(ReviewReportedEvent e) { relay(ReviewEventTopics.REPORTED, e); }

    @EventListener
    public void on(ReviewApprovedEvent e) {
        relay(ReviewEventTopics.APPROVED, e);
        relay(ReviewEventTopics.SUBMITTED, e);
    }

    @EventListener
    public void on(ReviewRejectedEvent e) { relay(ReviewEventTopics.REJECTED, e); }

    @EventListener
    public void on(ReviewRepliedEvent e) { relay(ReviewEventTopics.REPLIED, e); }

    @EventListener
    public void on(ReviewStatisticsChangedEvent e) { relay(ReviewEventTopics.STATISTICS_CHANGED, e); }

    private void relay(String routingKey, Object event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip relaying to {}", routingKey);
            return;
        }
        try {
            String type = event.getClass().getSimpleName();
            publisher.publishDomainEvent(routingKey, EventEnvelope.of(type, event));
        } catch (Exception ex) {
            log.error("Failed to relay to {}", routingKey, ex);
        }
    }
}
