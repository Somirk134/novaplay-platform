package com.novaplay.module.search.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.search.application.service.SearchIndexApplicationService;
import com.novaplay.module.search.infrastructure.support.SearchMqConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component("searchIndexConsumer")
@Profile("!standalone")
public class SearchIndexConsumer extends AbstractEventConsumer<SearchIndexConsumer.Payload> {
    public static final String QUEUE = SearchMqConstants.INDEX_QUEUE;

    private final SearchIndexApplicationService indexService;

    public SearchIndexConsumer(SearchIndexApplicationService indexService) {
        super(Payload.class);
        this.indexService = indexService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null) {
            log.warn("SearchIndexConsumer received empty payload");
            return;
        }
        indexService.handleIndexEvent(envelope.getEventType(), payload.getBizId(), envelope.getEventId());
    }

    @Data
    public static class Payload {
        private Long bizId;
        private String bizType;
        private Long companionId;
        private Long serviceId;
        private Long gameId;
        private Long studioId;
        private Long reviewId;
    }
}
