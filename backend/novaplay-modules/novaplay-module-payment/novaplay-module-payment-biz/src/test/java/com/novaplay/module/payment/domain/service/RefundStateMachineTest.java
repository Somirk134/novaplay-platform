package com.novaplay.module.payment.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.RefundStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RefundStateMachineTest {

    @Test
    @DisplayName("PENDING can transition to SUCCESS")
    void pendingToSuccess() {
        assertDoesNotThrow(() -> RefundStateMachine.assertTransition(RefundStatus.PENDING, RefundStatus.SUCCESS));
    }

    @Test
    @DisplayName("PENDING can transition to FAILED")
    void pendingToFailed() {
        assertDoesNotThrow(() -> RefundStateMachine.assertTransition(RefundStatus.PENDING, RefundStatus.FAILED));
    }

    @Test
    @DisplayName("SUCCESS cannot transition")
    void successIsTerminal() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> RefundStateMachine.assertTransition(RefundStatus.SUCCESS, RefundStatus.FAILED));
        assertThat(ex.getCode()).isEqualTo(PaymentErrorCode.INVALID_STATUS_TRANSITION.getCode());
    }
}
