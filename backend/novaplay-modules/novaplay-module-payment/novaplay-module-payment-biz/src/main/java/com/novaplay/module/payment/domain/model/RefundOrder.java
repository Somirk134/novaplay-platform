package com.novaplay.module.payment.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.RefundStatus;
import com.novaplay.module.payment.domain.enums.RefundType;
import com.novaplay.module.payment.domain.model.vo.RefundNo;
import com.novaplay.module.payment.domain.service.RefundStateMachine;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Refund aggregate root.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RefundOrder {

    private Long id;
    private RefundNo refundNo;
    private Long paymentId;
    private Long orderId;
    private Long refundAmount;
    private RefundType refundType;
    private String refundReason;
    private RefundStatus status;
    private String channelRefundNo;
    private String idempotentKey;
    private LocalDateTime refundedAt;
    private LocalDateTime createdAt;

    public void apply() {
        assertStatus(RefundStatus.PENDING);
    }

    public void markProcessing() {
        assertStatus(RefundStatus.PENDING);
    }

    public void refundSuccess(String channelRefundNo, LocalDateTime at) {
        assertStatus(RefundStatus.PENDING);
        RefundStateMachine.assertTransition(status, RefundStatus.SUCCESS);
        this.status = RefundStatus.SUCCESS;
        this.channelRefundNo = channelRefundNo;
        this.refundedAt = at;
    }

    public void refundFailed() {
        assertStatus(RefundStatus.PENDING);
        RefundStateMachine.assertTransition(status, RefundStatus.FAILED);
        this.status = RefundStatus.FAILED;
    }

    private void assertStatus(RefundStatus expected) {
        if (status != expected) {
            throw new BusinessException(PaymentErrorCode.INVALID_REFUND_STATUS);
        }
    }
}
