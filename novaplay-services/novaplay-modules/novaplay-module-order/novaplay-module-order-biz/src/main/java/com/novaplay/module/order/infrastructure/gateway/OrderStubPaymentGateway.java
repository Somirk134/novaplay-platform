package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.order.domain.gateway.PaymentGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderPaymentGateway")
public class OrderStubPaymentGateway implements PaymentGateway {

    @Override
    public String createPayment(Long orderId, String orderNo, Long userId, long payAmount) {
        log.debug("Stub createPayment orderId={}, orderNo={}, payAmount={}", orderId, orderNo, payAmount);
        return "PAY-" + orderNo;
    }

    @Override
    public void cancelPayment(Long orderId) {
        log.debug("Stub cancelPayment orderId={}", orderId);
    }

    @Override
    public void applyRefund(Long orderId, long refundAmount, String reason) {
        log.debug("Stub applyRefund orderId={}, amount={}, reason={}", orderId, refundAmount, reason);
    }
}
