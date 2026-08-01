package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.order.domain.gateway.StatisticsGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderStatisticsGateway")
public class OrderStubStatisticsGateway implements StatisticsGateway {

    @Override
    public void recordOrderCreated(Long userId, Long companionId, Long studioId) {
        log.debug("Stub recordOrderCreated userId={}, companionId={}", userId, companionId);
    }

    @Override
    public void recordOrderCompleted(Long userId, Long companionId, Long studioId, long payAmount) {
        log.debug("Stub recordOrderCompleted companionId={}, payAmount={}", companionId, payAmount);
    }
}
