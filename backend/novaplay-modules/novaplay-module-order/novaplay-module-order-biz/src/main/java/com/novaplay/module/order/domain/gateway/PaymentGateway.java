package com.novaplay.module.order.domain.gateway;

public interface PaymentGateway {

    String createPayment(Long orderId, String orderNo, Long userId, long payAmount);

    void cancelPayment(Long orderId);

    void applyRefund(Long orderId, long refundAmount, String reason);
}
