package com.novaplay.module.search.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.search.api.event.SearchEventTopics;
import com.novaplay.module.search.domain.event.*;
import com.novaplay.module.search.infrastructure.support.SearchMqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchEventRelay {
    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(HotKeywordUpdatedEvent e) { relay(SearchEventTopics.HOT_UPDATED, e); }

    @EventListener
    public void on(SearchStatisticsChangedEvent e) { relay(SearchEventTopics.STATISTICS_CHANGED, e); }

    @EventListener
    public void on(SuggestUpdatedEvent e) { relay(SearchEventTopics.SUGGEST_UPDATED, e); }

    private void relay(String routingKey, Object event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip relaying to {}", routingKey);
            return;
        }
        try {
            publisher.publish(SearchMqConstants.SEARCH_EXCHANGE, routingKey,
                    EventEnvelope.of(event.getClass().getSimpleName(), event));
        } catch (Exception ex) {
            log.error("Failed to relay to {}", routingKey, ex);
        }
    }
}
