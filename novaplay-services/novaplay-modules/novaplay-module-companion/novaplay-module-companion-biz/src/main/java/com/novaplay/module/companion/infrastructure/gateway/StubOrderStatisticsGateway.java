package com.novaplay.module.companion.infrastructure.gateway;

import com.novaplay.module.companion.domain.gateway.OrderStatisticsGateway;
import org.springframework.stereotype.Component;

@Component
public class StubOrderStatisticsGateway implements OrderStatisticsGateway {
    @Override
    public int countCompletedOrders(Long companionId) { return 0; }
    @Override
    public long sumTotalIncome(Long companionId) { return 0L; }
}
