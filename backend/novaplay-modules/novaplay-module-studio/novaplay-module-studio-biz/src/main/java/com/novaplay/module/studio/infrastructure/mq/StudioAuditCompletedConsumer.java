package com.novaplay.module.studio.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.studio.application.command.AuditStudioCommand;
import com.novaplay.module.studio.application.service.StudioApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("studioAuditCompletedConsumer")
public class StudioAuditCompletedConsumer extends AbstractEventConsumer<StudioAuditCompletedConsumer.Payload> {

    public static final String QUEUE = "studio.audit.completed.queue";

    private final StudioApplicationService applicationService;

    public StudioAuditCompletedConsumer(StudioApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getApplyId() == null) {
            log.warn("StudioAuditCompletedConsumer received empty payload");
            return;
        }
        AuditStudioCommand cmd = new AuditStudioCommand();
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
        private Long applyId;
        private String status;
        private String reason;
    }
}
