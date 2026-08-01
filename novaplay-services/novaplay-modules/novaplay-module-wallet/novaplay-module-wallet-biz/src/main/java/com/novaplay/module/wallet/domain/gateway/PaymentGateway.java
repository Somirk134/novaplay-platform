package com.novaplay.module.wallet.domain.gateway;

public interface PaymentGateway {
    String createRechargePayment(Long userId, Long amount, String payChannel, String idempotentKey);
}
