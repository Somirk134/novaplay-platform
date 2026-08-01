package com.novaplay.module.studio.application.command;

import lombok.Data;

@Data
public class AuditStudioCommand {
    private Long applyId;
    private boolean approved;
    private String rejectReason;
    private Long auditorId;
}
