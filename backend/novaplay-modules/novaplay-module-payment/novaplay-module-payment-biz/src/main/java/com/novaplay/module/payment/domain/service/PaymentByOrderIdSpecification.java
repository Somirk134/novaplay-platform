package com.novaplay.module.payment.domain.service;

import com.novaplay.module.payment.domain.model.Payment;

public final class PaymentByOrderIdSpecification {

    private PaymentByOrderIdSpecification() {
    }

    public static boolean isSatisfiedBy(Payment payment, Long orderId) {
        return payment != null && orderId != null && orderId.equals(payment.getOrderId());
    }
}
