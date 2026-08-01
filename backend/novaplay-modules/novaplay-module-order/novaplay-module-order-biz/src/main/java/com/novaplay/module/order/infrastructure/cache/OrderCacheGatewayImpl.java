package com.novaplay.module.order.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.order.application.support.OrderCacheKeys;
import com.novaplay.module.order.domain.gateway.OrderCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderCacheGatewayImpl implements OrderCacheGateway {

    private final CacheService cacheService;

    @Override
    public void evictDetail(Long orderId) {
        cacheService.delete(OrderCacheKeys.detail(orderId));
    }

    @Override
    public void evictList(Long userId, Long companionId, Long studioId) {
        cacheService.delete(OrderCacheKeys.list(userId, companionId, studioId));
    }

    @Override
    public void evictUser(Long userId) {
        cacheService.delete(OrderCacheKeys.user(userId));
    }

    @Override
    public void evictCompanion(Long companionId) {
        cacheService.delete(OrderCacheKeys.companion(companionId));
    }

    @Override
    public void evictStudio(Long studioId) {
        cacheService.delete(OrderCacheKeys.studio(studioId));
    }

    @Override
    public void evictStatistics(Long userId, Long companionId, Long studioId) {
        cacheService.delete(OrderCacheKeys.statistics(userId, companionId, studioId));
    }
}
