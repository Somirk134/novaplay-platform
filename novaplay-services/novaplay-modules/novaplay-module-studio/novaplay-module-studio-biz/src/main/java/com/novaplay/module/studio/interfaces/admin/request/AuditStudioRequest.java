package com.novaplay.module.studio.interfaces.admin.request;

import lombok.Data;

@Data
public class AuditStudioRequest {
    private Long applyId;
    private boolean approved;
    private String rejectReason;
    private Long auditorId;
}
