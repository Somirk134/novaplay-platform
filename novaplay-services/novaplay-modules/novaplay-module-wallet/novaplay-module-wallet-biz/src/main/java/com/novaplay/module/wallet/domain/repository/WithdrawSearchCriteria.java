package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.enums.WithdrawAuditStatus;
import com.novaplay.module.wallet.domain.enums.WithdrawStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WithdrawSearchCriteria {
    private String withdrawNo;
    private Long accountId;
    private WithdrawStatus status;
    private WithdrawAuditStatus auditStatus;
}
