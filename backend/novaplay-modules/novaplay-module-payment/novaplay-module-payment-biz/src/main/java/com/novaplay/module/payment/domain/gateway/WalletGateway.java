package com.novaplay.module.payment.domain.gateway;

public interface WalletGateway {

    void freezeBalance(Long userId, Long orderId, long amount);

    void unfreezeBalance(Long userId, Long orderId, long amount);
}
