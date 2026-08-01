package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.order.domain.gateway.WalletGateway;
import com.novaplay.module.wallet.api.WalletApi;
import com.novaplay.module.wallet.api.dto.EscrowRequest;
import com.novaplay.module.wallet.api.dto.SettlementRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(WalletApi.class)
@RequiredArgsConstructor
public class OrderWalletGatewayImpl implements WalletGateway {

    private final WalletApi walletApi;

    @Override
    public void freezeEscrow(Long orderId, Long userId, long amount) {
        EscrowRequest request = new EscrowRequest();
        request.setOrderId(orderId);
        request.setUserId(userId);
        request.setAmount(amount);
        request.setIdempotentKey("order:escrow:" + orderId);
        walletApi.freezeEscrow(request);
    }

    @Override
    public void releaseEscrow(Long orderId) {
        walletApi.releaseEscrow(orderId);
    }

    @Override
    public void settleIncome(Long orderId, Long companionId, Long studioId,
                             long companionIncome, long studioFee) {
        SettlementRequest request = new SettlementRequest();
        request.setOrderId(orderId);
        request.setCompanionId(companionId);
        request.setStudioId(studioId);
        request.setCompanionIncome(companionIncome);
        request.setStudioFee(studioFee);
        request.setOrderAmount(companionIncome + studioFee);
        request.setPlatformFee(0L);
        request.setIdempotentKey("order:settle:" + orderId);
        walletApi.settleIncome(request);
    }
}
