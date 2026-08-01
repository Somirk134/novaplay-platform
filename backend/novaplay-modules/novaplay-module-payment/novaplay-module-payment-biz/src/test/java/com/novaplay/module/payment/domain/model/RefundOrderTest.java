package com.novaplay.module.payment.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.RefundStatus;
import com.novaplay.module.payment.domain.enums.RefundType;
import com.novaplay.module.payment.domain.model.vo.RefundNo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RefundOrderTest {

    private RefundOrder pendingRefund() {
        return PaymentFactory.createRefund(RefundNo.of("R1001"), 1L, 10L,
                1000L, RefundType.FULL, "用户申请退款", "refund-key-1", LocalDateTime.now());
    }

    @Test
    @DisplayName("factory creates PENDING refund")
    void factory_defaults() {
        RefundOrder refund = pendingRefund();
        assertThat(refund.getStatus()).isEqualTo(RefundStatus.PENDING);
        assertThat(refund.getRefundAmount()).isEqualTo(1000L);
    }

    @Test
    @DisplayName("refundSuccess transitions to SUCCESS")
    void refundSuccess() {
        RefundOrder refund = pendingRefund();
        LocalDateTime now = LocalDateTime.now();
        refund.refundSuccess("WXR123", now);
        assertThat(refund.getStatus()).isEqualTo(RefundStatus.SUCCESS);
        assertThat(refund.getChannelRefundNo()).isEqualTo("WXR123");
        assertThat(refund.getRefundedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("refundFailed transitions to FAILED")
    void refundFailed() {
        RefundOrder refund = pendingRefund();
        refund.refundFailed();
        assertThat(refund.getStatus()).isEqualTo(RefundStatus.FAILED);
    }

    @Test
    @DisplayName("invalid refundSuccess throws")
    void invalidRefundSuccess() {
        RefundOrder refund = pendingRefund();
        refund.refundSuccess("WXR123", LocalDateTime.now());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> refund.refundSuccess("WXR456", LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(PaymentErrorCode.INVALID_REFUND_STATUS.getCode());
    }
}
