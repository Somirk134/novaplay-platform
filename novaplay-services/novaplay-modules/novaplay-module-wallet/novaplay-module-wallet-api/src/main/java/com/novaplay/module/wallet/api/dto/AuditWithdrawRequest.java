package com.novaplay.module.wallet.api.dto;

import lombok.Data;

@Data
public class AuditWithdrawRequest {
    private Long withdrawId;
    private String auditStatus;
    private String remark;
}
