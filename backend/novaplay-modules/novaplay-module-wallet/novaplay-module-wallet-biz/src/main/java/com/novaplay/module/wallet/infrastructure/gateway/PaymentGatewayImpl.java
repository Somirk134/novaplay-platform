package com.novaplay.module.wallet.infrastructure.gateway;

import com.novaplay.module.payment.api.PaymentApi;
import com.novaplay.module.payment.api.dto.CreatePaymentRequest;
import com.novaplay.module.wallet.domain.gateway.PaymentGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class PaymentGatewayImpl implements PaymentGateway {
    private final PaymentApi paymentApi;

    @Override
    public String createRechargePayment(Long userId, Long amount, String payChannel, String idempotentKey) {
        CreatePaymentRequest request = new CreatePaymentRequest();
        request.setOrderId(0L);
        request.setUserId(userId);
        request.setPayAmount(amount);
        request.setTotalAmount(amount);
        request.setPayChannel(payChannel);
        request.setIdempotentKey(idempotentKey);
        return paymentApi.createPayment(request);
    }
}
