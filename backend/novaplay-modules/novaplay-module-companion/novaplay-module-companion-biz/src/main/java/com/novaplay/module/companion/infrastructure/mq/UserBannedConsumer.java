package com.novaplay.module.companion.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.companion.application.command.BanCompanionCommand;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserBannedConsumer extends AbstractEventConsumer<UserBannedConsumer.Payload> {

    public static final String QUEUE = "companion.user.banned.queue";

    private final CompanionRepository companionRepository;
    private final CompanionApplicationService applicationService;

    public UserBannedConsumer(CompanionRepository companionRepository,
                              CompanionApplicationService applicationService) {
        super(Payload.class);
        this.companionRepository = companionRepository;
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getUserId() == null) {
            log.warn("UserBannedConsumer received empty payload");
            return;
        }
        companionRepository.findByUserId(payload.getUserId()).ifPresent(companion -> {
            BanCompanionCommand cmd = new BanCompanionCommand();
            cmd.setCompanionId(companion.getId());
            cmd.setReason(payload.getReason() != null ? payload.getReason() : "用户被封禁");
            applicationService.ban(cmd);
        });
    }

    @Data
    public static class Payload {
        private Long companionId;
        private Long userId;
        private Long applyId;
        private Long orderId;
        private String status;
        private String reason;
    }
}
