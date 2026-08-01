package com.novaplay.module.studio.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.studio.application.command.BanStudioCommand;
import com.novaplay.module.studio.application.service.StudioApplicationService;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("studioUserBannedConsumer")
public class StudioUserBannedConsumer extends AbstractEventConsumer<StudioUserBannedConsumer.Payload> {

    public static final String QUEUE = "studio.user.banned.queue";

    private final StudioRepository studioRepository;
    private final StudioApplicationService applicationService;

    public StudioUserBannedConsumer(StudioRepository studioRepository,
                                    StudioApplicationService applicationService) {
        super(Payload.class);
        this.studioRepository = studioRepository;
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getUserId() == null) {
            log.warn("StudioUserBannedConsumer received empty payload");
            return;
        }
        studioRepository.findByOwnerId(payload.getUserId()).ifPresent(studio -> {
            BanStudioCommand cmd = new BanStudioCommand();
            cmd.setStudioId(studio.getId());
            cmd.setReason(payload.getReason() != null ? payload.getReason() : "用户被封禁");
            applicationService.ban(cmd);
        });
    }

    @Data
    public static class Payload {
        private Long userId;
        private String reason;
    }
}
