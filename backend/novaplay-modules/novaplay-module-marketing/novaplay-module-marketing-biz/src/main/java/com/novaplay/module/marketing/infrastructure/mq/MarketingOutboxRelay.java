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
            long delay = event.getRetryCount() >= 2 ? 30 : (event.getRetryCount() == 1 ? 5 : 1);
            event.markFailed(ex.getMessage(), LocalDateTime.now().plusSeconds(delay));
            if (event.getRetryCount() >= 3) {
                event.markDead("DLQ after 3 retries: " + ex.getMessage());
            }
            return false;
        }
    }
}
