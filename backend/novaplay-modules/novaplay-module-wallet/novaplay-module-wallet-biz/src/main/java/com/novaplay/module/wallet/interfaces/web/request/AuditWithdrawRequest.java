package com.novaplay.module.wallet.interfaces.web.request;

import lombok.Data;

@Data
public class AuditWithdrawRequest {
    private String auditStatus;
    private String remark;
}
