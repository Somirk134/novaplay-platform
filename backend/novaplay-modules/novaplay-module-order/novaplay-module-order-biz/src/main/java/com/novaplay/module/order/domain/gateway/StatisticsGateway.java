package com.novaplay.module.order.domain.gateway;

public interface StatisticsGateway {

    void recordOrderCreated(Long userId, Long companionId, Long studioId);

    void recordOrderCompleted(Long userId, Long companionId, Long studioId, long payAmount);
}
