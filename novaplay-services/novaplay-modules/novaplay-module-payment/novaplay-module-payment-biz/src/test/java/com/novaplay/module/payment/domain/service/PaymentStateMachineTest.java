package com.novaplay.module.payment.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentStateMachineTest {

    @Test
    @DisplayName("PENDING can transition to SUCCESS")
    void pendingToSuccess() {
        assertDoesNotThrow(() -> PaymentStateMachine.assertTransition(PaymentStatus.PENDING, PaymentStatus.SUCCESS));
    }

    @Test
    @DisplayName("PENDING can transition to FAILED")
    void pendingToFailed() {
        assertDoesNotThrow(() -> PaymentStateMachine.assertTransition(PaymentStatus.PENDING, PaymentStatus.FAILED));
    }

    @Test
    @DisplayName("PENDING can transition to CLOSED")
    void pendingToClosed() {
        assertDoesNotThrow(() -> PaymentStateMachine.assertTransition(PaymentStatus.PENDING, PaymentStatus.CLOSED));
    }

    @Test
    @DisplayName("SUCCESS cannot transition")
    void successIsTerminal() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> PaymentStateMachine.assertTransition(PaymentStatus.SUCCESS, PaymentStatus.CLOSED));
        assertThat(ex.getCode()).isEqualTo(PaymentErrorCode.INVALID_STATUS_TRANSITION.getCode());
    }
}
