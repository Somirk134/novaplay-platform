package com.novaplay.module.governance.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.infrastructure.support.GovernanceMqConstants;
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
public class ReportOutboxRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    public boolean relay(GovOutboxEvent event) {
        if (event.getStatus() == GovOutboxStatus.DEAD) {
            log.warn("Skip DEAD report outbox event {} → {}", event.getEventId(), GovernanceMqConstants.REPORT_DLQ);
            return false;
        }
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip report outbox relay");
            return false;
        }
        try {
            publisher.publishDomainEvent(event.getRoutingKey(),
                    EventEnvelope.of(event.getEventType(), event.getPayloadJson()));
            event.markSent(LocalDateTime.now());
            return true;
        } catch (Exception ex) {
            log.error("Failed to relay report outbox event {}", event.getEventId(), ex);
            boolean lastAttempt = event.getRetryCount() >= 2;
            String message = lastAttempt
                    ? "DLQ " + GovernanceMqConstants.REPORT_DLQ + " after 3 retries: " + ex.getMessage()
                    : ex.getMessage();
            long delaySeconds = lastAttempt ? 7L * 24 * 3600 : (event.getRetryCount() == 1 ? 5 : 1);
            event.markRetry(message, LocalDateTime.now().plusSeconds(delaySeconds));
            return false;
        }
    }
}
