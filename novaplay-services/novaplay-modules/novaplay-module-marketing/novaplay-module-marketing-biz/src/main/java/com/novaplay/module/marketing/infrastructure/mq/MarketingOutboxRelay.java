package com.novaplay.module.marketing.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
import com.novaplay.module.marketing.infrastructure.support.MarketingMqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingOutboxRelay {
    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    public boolean relay(MarketingOutboxEvent event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip marketing outbox relay");
            return false;
        }
        try {
            publisher.publish(MarketingMqConstants.MARKETING_EXCHANGE, event.getRoutingKey(),
                    EventEnvelope.of(event.getEventType(), event.getPayload()));
            event.markSent(LocalDateTime.now());
            return true;
        } catch (Exception ex) {
            log.error("Failed to relay marketing outbox event {}", event.getEventId(), ex);
            event.markFailed(ex.getMessage(), LocalDateTime.now().plusSeconds(retryDelaySeconds(event.getRetryCount())));
            if (event.getRetryCount() >= 3) {
                publishToDlq(publisher, event, ex);
                event.markDead("DLQ after 3 retries: " + ex.getMessage());
            }
            return false;
        }
    }

    private long retryDelaySeconds(int currentRetryCount) {
        return switch (currentRetryCount) {
            case 0 -> 1L;
            case 1 -> 5L;
            default -> 30L;
        };
    }

    private void publishToDlq(MqPublisher publisher, MarketingOutboxEvent event, Exception ex) {
        try {
            publisher.publish(MarketingMqConstants.DLX, MarketingMqConstants.DLQ,
                    EventEnvelope.of(event.getEventType(), event.getPayload()));
        } catch (Exception dlqEx) {
            log.error("Failed to publish marketing outbox event {} to DLQ", event.getEventId(), dlqEx);
        }
    }
}
