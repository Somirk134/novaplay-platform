package com.novaplay.module.order.domain.gateway;

public interface OrderCacheGateway {

    void evictDetail(Long orderId);

    void evictList(Long userId, Long companionId, Long studioId);

    void evictUser(Long userId);

    void evictCompanion(Long companionId);

    void evictStudio(Long studioId);

    void evictStatistics(Long userId, Long companionId, Long studioId);
}
