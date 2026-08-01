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
@Component("socialInboundConsumer")
@Profile("!standalone")
public class SocialInboundConsumer extends AbstractEventConsumer<SocialInboundConsumer.Payload> {
    public static final String QUEUE = SocialMqConstants.INBOUND_QUEUE;
    private final SocialInboundApplicationService inboundService;

    public SocialInboundConsumer(SocialInboundApplicationService inboundService) {
        super(Payload.class);
        this.inboundService = inboundService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        if (envelope.getPayload() == null) {
            log.warn("SocialInboundConsumer empty payload eventId={}", envelope.getEventId());
            return;
        }
        Payload p = envelope.getPayload();
        Map<String, Object> map = new HashMap<>();
        map.put("userId", p.getUserId());
        map.put("companionId", p.getCompanionId());
        map.put("studioId", p.getStudioId());
        map.put("postId", p.getPostId());
        map.put("keyword", p.getKeyword());
        map.put("reviewId", p.getReviewId());
        inboundService.handleInbound(envelope.getEventType(), envelope.getEventId(), map);
    }

    @Data
    public static class Payload {
        private Long userId;
        private Long companionId;
        private Long studioId;
        private Long postId;
        private String keyword;
        private Long reviewId;
    }
}
