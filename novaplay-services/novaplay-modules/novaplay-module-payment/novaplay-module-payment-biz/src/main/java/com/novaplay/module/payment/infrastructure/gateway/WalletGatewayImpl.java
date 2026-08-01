package com.novaplay.module.payment.infrastructure.gateway;

import com.novaplay.module.payment.domain.gateway.WalletGateway;
import com.novaplay.module.wallet.api.WalletApi;
import com.novaplay.module.wallet.api.dto.FreezeBalanceRequest;
import com.novaplay.module.wallet.api.dto.UnfreezeBalanceRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(WalletApi.class)
@RequiredArgsConstructor
public class WalletGatewayImpl implements WalletGateway {

    private final WalletApi walletApi;

    @Override
    public void freezeBalance(Long userId, Long orderId, long amount) {
        FreezeBalanceRequest request = new FreezeBalanceRequest();
        request.setOwnerId(userId);
        request.setOwnerType("USER");
        request.setOrderId(orderId);
        request.setAmount(amount);
        request.setFreezeType("ORDER_PAY");
        request.setIdempotentKey("pay:freeze:" + orderId);
        walletApi.freezeBalance(request);
    }

    @Override
    public void unfreezeBalance(Long userId, Long orderId, long amount) {
        UnfreezeBalanceRequest request = new UnfreezeBalanceRequest();
        request.setOwnerId(userId);
        request.setOwnerType("USER");
        request.setOrderId(orderId);
        request.setAmount(amount);
        request.setIdempotentKey("pay:unfreeze:" + orderId);
        walletApi.unfreezeBalance(request);
    }
}
