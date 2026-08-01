package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class AuditCompanionCommand {
    private Long applyId;
    private boolean approved;
    private String rejectReason;
    private Long auditorId;
}
