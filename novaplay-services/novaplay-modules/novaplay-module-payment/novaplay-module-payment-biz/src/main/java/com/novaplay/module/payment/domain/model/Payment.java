package com.novaplay.module.payment.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PayScene;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.PaymentStatus;
import com.novaplay.module.payment.domain.model.vo.PaymentNo;
import com.novaplay.module.payment.domain.service.PaymentStateMachine;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Payment aggregate root.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Payment {

    private Long id;
    private PaymentNo paymentNo;
    private Long orderId;
    private Long userId;
    private Long totalAmount;
    private Long payAmount;
    private Long discountAmount;
    private Long balanceAmount;
    private Long thirdAmount;
    private PayChannel payChannel;
    private PayScene payScene;
    private PaymentStatus status;
    private String channelTradeNo;
    private String idempotentKey;
    private LocalDateTime paidAt;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
    @Builder.Default
    private List<PaymentDetail> details = new ArrayList<>();

    public List<PaymentDetail> getDetails() {
        return Collections.unmodifiableList(details);
    }

    public void initiatePay() {
        assertStatus(PaymentStatus.PENDING);
    }

    public void markPaying() {
        assertStatus(PaymentStatus.PENDING);
    }

    public void paySuccess(String channelTradeNo, LocalDateTime at) {
        assertStatus(PaymentStatus.PENDING);
        PaymentStateMachine.assertTransition(status, PaymentStatus.SUCCESS);
        this.status = PaymentStatus.SUCCESS;
        this.channelTradeNo = channelTradeNo;
        this.paidAt = at;
        details.forEach(d -> d = d); // details status updated externally via factory
    }

    public void payFailed() {
        assertStatus(PaymentStatus.PENDING);
        PaymentStateMachine.assertTransition(status, PaymentStatus.FAILED);
        this.status = PaymentStatus.FAILED;
    }

    public void close() {
        if (status != PaymentStatus.PENDING && status != PaymentStatus.FAILED) {
            throw new BusinessException(PaymentErrorCode.INVALID_PAYMENT_STATUS);
        }
        PaymentStateMachine.assertTransition(status, PaymentStatus.CLOSED);
        this.status = PaymentStatus.CLOSED;
    }

    public boolean canRefund() {
        return status == PaymentStatus.SUCCESS;
    }

    private void assertStatus(PaymentStatus expected) {
        if (status != expected) {
            throw new BusinessException(PaymentErrorCode.INVALID_PAYMENT_STATUS);
        }
    }
}
