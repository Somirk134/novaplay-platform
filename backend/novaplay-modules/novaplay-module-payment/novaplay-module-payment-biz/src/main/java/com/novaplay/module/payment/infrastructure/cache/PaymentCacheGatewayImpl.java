package com.novaplay.module.payment.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.payment.application.support.PaymentCacheKeys;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.gateway.PaymentCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class PaymentCacheGatewayImpl implements PaymentCacheGateway {

    private final CacheService cacheService;

    @Override
    public void evictPayment(Long paymentId) {
        cacheService.delete(PaymentCacheKeys.detail(paymentId));
    }

    @Override
    public void evictByOrder(Long orderId) {
        cacheService.delete(PaymentCacheKeys.order(orderId));
    }

    @Override
    public void evictRefund(Long refundId) {
        cacheService.delete(PaymentCacheKeys.refund(refundId));
    }

    @Override
    public void evictNotify(Long paymentId) {
        cacheService.delete(PaymentCacheKeys.notify(paymentId));
    }

    @Override
    public void evictChannel(PayChannel channel) {
        if (channel != null) {
            cacheService.delete(PaymentCacheKeys.channel(channel.name()));
        }
    }

    @Override
    public void evictIdempotent(String idempotentKey) {
        cacheService.delete(PaymentCacheKeys.idempotent(idempotentKey));
    }
}
