package com.novaplay.module.social.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.social.application.service.SocialInboundApplicationService;
import com.novaplay.module.social.infrastructure.support.SocialMqConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component("socialFeedProjectionConsumer")
@Profile("!standalone")
public class FeedProjectionConsumer extends AbstractEventConsumer<FeedProjectionConsumer.Payload> {
    public static final String QUEUE = SocialMqConstants.FEED_PROJECTION_QUEUE;
    private final SocialInboundApplicationService inboundService;

    public FeedProjectionConsumer(SocialInboundApplicationService inboundService) {
        super(Payload.class);
        this.inboundService = inboundService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        if (envelope.getPayload() == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("postId", envelope.getPayload().getPostId());
        map.put("authorId", envelope.getPayload().getAuthorId());
        inboundService.handleInbound(envelope.getEventType(), envelope.getEventId(), map);
    }

    @Data
    public static class Payload {
        private Long postId;
        private Long authorId;
    }
}
