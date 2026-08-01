package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class AuditWithdrawCommand {
    private Long withdrawId;
    private String auditStatus;
    private String remark;
}
