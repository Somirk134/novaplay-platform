package com.novaplay.module.payment.domain.gateway;

import com.novaplay.module.payment.domain.enums.PayChannel;

public interface PaymentCacheGateway {

    void evictPayment(Long paymentId);

    void evictByOrder(Long orderId);

    void evictRefund(Long refundId);

    void evictNotify(Long paymentId);

    void evictChannel(PayChannel channel);

    void evictIdempotent(String idempotentKey);
}
