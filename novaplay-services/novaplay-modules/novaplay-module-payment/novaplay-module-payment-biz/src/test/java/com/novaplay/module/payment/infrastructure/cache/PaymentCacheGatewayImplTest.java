package com.novaplay.module.payment.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.payment.application.support.PaymentCacheKeys;
import com.novaplay.module.payment.domain.enums.PayChannel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymentCacheGatewayImplTest {

    @Mock private CacheService cacheService;
    @InjectMocks private PaymentCacheGatewayImpl gateway;

    @Test
    @DisplayName("evictPayment clears detail cache")
    void evictPayment() {
        gateway.evictPayment(1L);
        verify(cacheService).delete(PaymentCacheKeys.detail(1L));
    }

    @Test
    @DisplayName("evictByOrder clears order cache")
    void evictByOrder() {
        gateway.evictByOrder(10L);
        verify(cacheService).delete(PaymentCacheKeys.order(10L));
    }

    @Test
    @DisplayName("evictChannel clears channel cache")
    void evictChannel() {
        gateway.evictChannel(PayChannel.WECHAT);
        verify(cacheService).delete(PaymentCacheKeys.channel("WECHAT"));
    }
}
