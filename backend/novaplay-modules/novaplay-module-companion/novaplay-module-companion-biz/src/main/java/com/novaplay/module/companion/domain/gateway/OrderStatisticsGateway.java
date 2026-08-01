package com.novaplay.module.companion.domain.gateway;

public interface OrderStatisticsGateway {
    int countCompletedOrders(Long companionId);
    long sumTotalIncome(Long companionId);
}
