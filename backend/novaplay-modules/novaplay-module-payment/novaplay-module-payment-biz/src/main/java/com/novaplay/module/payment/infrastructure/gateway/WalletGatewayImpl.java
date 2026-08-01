package com.novaplay.module.payment.infrastructure.gateway;

import com.novaplay.module.payment.domain.gateway.WalletGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("paymentWalletGateway")
public class WalletGatewayImpl implements WalletGateway {

    @Override
    public void freezeBalance(Long userId, Long orderId, long amount) {
        log.debug("Stub freezeBalance userId={}, orderId={}, amount={}", userId, orderId, amount);
    }

    @Override
    public void unfreezeBalance(Long userId, Long orderId, long amount) {
        log.debug("Stub unfreezeBalance userId={}, orderId={}, amount={}", userId, orderId, amount);
    }
}
