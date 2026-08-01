package com.novaplay.module.companion.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.companion.application.command.AuditCompanionCommand;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AuditCompletedConsumer extends AbstractEventConsumer<AuditCompletedConsumer.Payload> {

    public static final String QUEUE = "companion.audit.completed.queue";

    private final CompanionApplicationService applicationService;

    public AuditCompletedConsumer(CompanionApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getApplyId() == null) {
            log.warn("AuditCompletedConsumer received empty payload");
            return;
        }
        AuditCompanionCommand cmd = new AuditCompanionCommand();
        cmd.setApplyId(payload.getApplyId());
        cmd.setApproved(isApproved(payload.getStatus()));
        cmd.setRejectReason(payload.getReason());
        applicationService.audit(cmd);
    }

    private boolean isApproved(String status) {
        if (status == null) {
            return false;
        }
        return "APPROVED".equalsIgnoreCase(status) || "PASSED".equalsIgnoreCase(status);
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
