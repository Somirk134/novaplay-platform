package com.novaplay.module.payment.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.model.RefundOrder;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.domain.repository.RefundRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PaymentDomainService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;

    public Payment requirePayment(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND));
    }

    public Payment requirePaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND));
    }

    public RefundOrder requireRefund(Long refundId) {
        return refundRepository.findById(refundId)
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.REFUND_NOT_FOUND));
    }

    public void assertNoActivePayment(Long orderId) {
        paymentRepository.findByOrderId(orderId).ifPresent(p -> {
            if (p.getStatus().name().equals("PENDING") || p.getStatus().name().equals("SUCCESS")) {
                throw new BusinessException(PaymentErrorCode.DUPLICATE_PAYMENT);
            }
        });
    }
}
