package com.novaplay.module.wallet.domain.model;

import lombok.*;
import java.time.LocalDateTime;
import com.novaplay.module.wallet.domain.enums.WithdrawStatus;
import com.novaplay.module.wallet.domain.enums.WithdrawAuditStatus;
import com.novaplay.module.wallet.domain.model.vo.WithdrawNo;
import com.novaplay.module.wallet.domain.service.WithdrawStateMachine;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WalletWithdraw {
    private Long id;
    private WithdrawNo withdrawNo;
    private Long accountId;
    private long amount;
    private long fee;
    private Long bankAccountId;
    private WithdrawStatus status;
    private WithdrawAuditStatus auditStatus;
    private LocalDateTime createdAt;

    public void approve() {
        WithdrawStateMachine.assertAuditTransition(auditStatus, WithdrawAuditStatus.APPROVED);
        auditStatus = WithdrawAuditStatus.APPROVED;
    }

    public void reject() {
        WithdrawStateMachine.assertAuditTransition(auditStatus, WithdrawAuditStatus.REJECTED);
        auditStatus = WithdrawAuditStatus.REJECTED;
        WithdrawStateMachine.assertTransition(status, WithdrawStatus.CANCELLED);
        status = WithdrawStatus.CANCELLED;
    }

    public void markProcessing() {
        assertAudit(WithdrawAuditStatus.APPROVED);
        WithdrawStateMachine.assertTransition(status, WithdrawStatus.PROCESSING);
        status = WithdrawStatus.PROCESSING;
    }

    public void success() {
        assertAudit(WithdrawAuditStatus.APPROVED);
        WithdrawStateMachine.assertTransition(status, WithdrawStatus.SUCCESS);
        status = WithdrawStatus.SUCCESS;
    }

    public void fail() {
        WithdrawStateMachine.assertTransition(status, WithdrawStatus.FAILED);
        status = WithdrawStatus.FAILED;
    }

    private void assertAudit(WithdrawAuditStatus expected) {
        if (auditStatus != expected) {
            throw new com.novaplay.common.exception.BusinessException(WalletErrorCode.INVALID_WITHDRAW_STATUS);
        }
    }

}
