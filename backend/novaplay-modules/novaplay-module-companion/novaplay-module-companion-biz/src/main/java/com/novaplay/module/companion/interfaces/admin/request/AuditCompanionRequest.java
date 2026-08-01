package com.novaplay.module.companion.interfaces.admin.request;

import lombok.Data;

@Data
public class AuditCompanionRequest {
    private Long applyId;
    private boolean approved;
    private String rejectReason;
    private Long auditorId;
}
