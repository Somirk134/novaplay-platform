package com.novaplay.module.search.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.search.domain.model.SearchOutboxEvent;
import com.novaplay.module.search.infrastructure.support.SearchMqConstants;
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
public class SearchOutboxRelay {
    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    public boolean relay(SearchOutboxEvent event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip outbox relay");
            return false;
        }
        try {
            publisher.publish(SearchMqConstants.SEARCH_EXCHANGE, event.getRoutingKey(),
                    EventEnvelope.of(event.getEventType(), event.getPayloadJson()));
            event.markSent(LocalDateTime.now());
            return true;
        } catch (Exception ex) {
            log.error("Failed to relay outbox event {}", event.getEventId(), ex);
            event.markFailed(ex.getMessage(), LocalDateTime.now().plusSeconds(30));
            return false;
        }
    }
}
