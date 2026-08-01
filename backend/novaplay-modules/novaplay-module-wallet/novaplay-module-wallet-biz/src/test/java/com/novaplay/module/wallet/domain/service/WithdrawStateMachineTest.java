package com.novaplay.module.wallet.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.domain.enums.WithdrawAuditStatus;
import com.novaplay.module.wallet.domain.enums.WithdrawStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WithdrawStateMachineTest {
    @Test
    @DisplayName("PENDING to PROCESSING allowed")
    void pendingToProcessing() {
        assertDoesNotThrow(() -> WithdrawStateMachine.assertTransition(WithdrawStatus.PENDING, WithdrawStatus.PROCESSING));
    }

    @Test
    @DisplayName("invalid transition throws")
    void invalid() {
        assertThrows(BusinessException.class,
                () -> WithdrawStateMachine.assertTransition(WithdrawStatus.SUCCESS, WithdrawStatus.PENDING));
    }

    @Test
    @DisplayName("audit approve allowed from PENDING")
    void auditApprove() {
        assertDoesNotThrow(() -> WithdrawStateMachine.assertAuditTransition(WithdrawAuditStatus.PENDING, WithdrawAuditStatus.APPROVED));
    }
}
