package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.order.domain.gateway.WalletGateway;
import com.novaplay.module.wallet.api.WalletApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnMissingBean(WalletApi.class)
public class OrderStubWalletGateway implements WalletGateway {

    @Override
    public void freezeEscrow(Long orderId, Long userId, long amount) {
        log.debug("Stub freezeEscrow orderId={}, userId={}, amount={}", orderId, userId, amount);
    }

    @Override
    public void releaseEscrow(Long orderId) {
        log.debug("Stub releaseEscrow orderId={}", orderId);
    }

    @Override
    public void settleIncome(Long orderId, Long companionId, Long studioId,
                             long companionIncome, long studioFee) {
        log.debug("Stub settleIncome orderId={}, companionIncome={}", orderId, companionIncome);
    }
}
