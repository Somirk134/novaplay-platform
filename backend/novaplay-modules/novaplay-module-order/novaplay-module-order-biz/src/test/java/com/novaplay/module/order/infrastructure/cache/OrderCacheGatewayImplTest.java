package com.novaplay.module.order.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.order.application.support.OrderCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OrderCacheGatewayImplTest {

    @Mock private CacheService cacheService;
    @InjectMocks private OrderCacheGatewayImpl gateway;

    @Test
    @DisplayName("evictDetail clears detail cache")
    void evictDetail() {
        gateway.evictDetail(1L);
        verify(cacheService).delete(OrderCacheKeys.detail(1L));
    }

    @Test
    @DisplayName("evictUser clears user list cache")
    void evictUser() {
        gateway.evictUser(100L);
        verify(cacheService).delete(OrderCacheKeys.user(100L));
    }

    @Test
    @DisplayName("evictStatistics clears statistics cache")
    void evictStatistics() {
        gateway.evictStatistics(1L, 2L, 3L);
        verify(cacheService).delete(OrderCacheKeys.statistics(1L, 2L, 3L));
    }
}
