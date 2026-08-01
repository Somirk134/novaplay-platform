package com.novaplay.module.studio.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.studio.application.service.StudioMemberApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CompanionQuitConsumer extends AbstractEventConsumer<CompanionQuitConsumer.Payload> {

    public static final String QUEUE = "studio.companion.quit.queue";

    private final StudioMemberApplicationService memberApplicationService;

    public CompanionQuitConsumer(StudioMemberApplicationService memberApplicationService) {
        super(Payload.class);
        this.memberApplicationService = memberApplicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getCompanionId() == null) {
            log.warn("CompanionQuitConsumer received empty payload");
            return;
        }
        memberApplicationService.handleCompanionQuit(payload.getCompanionId());
    }

    @Data
    public static class Payload {
        private Long companionId;
        private Long userId;
        private String status;
        private String reason;
    }
}
