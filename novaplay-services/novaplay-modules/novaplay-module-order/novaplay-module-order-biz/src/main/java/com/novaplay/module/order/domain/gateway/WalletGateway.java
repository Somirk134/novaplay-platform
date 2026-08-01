package com.novaplay.module.order.domain.gateway;

public interface WalletGateway {

    void freezeEscrow(Long orderId, Long userId, long amount);

    void releaseEscrow(Long orderId);

    void settleIncome(Long orderId, Long companionId, Long studioId, long companionIncome, long studioFee);
}
