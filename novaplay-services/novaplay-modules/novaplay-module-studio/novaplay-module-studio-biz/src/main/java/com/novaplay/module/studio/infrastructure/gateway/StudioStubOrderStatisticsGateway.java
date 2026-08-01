package com.novaplay.module.studio.infrastructure.gateway;

import com.novaplay.module.studio.domain.gateway.OrderStatisticsGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("studioOrderStatisticsGateway")
public class StudioStubOrderStatisticsGateway implements OrderStatisticsGateway {

    @Override
    public long getOrderCount(Long studioId) {
        return 0L;
    }

    @Override
    public long getTotalAmount(Long studioId) {
        return 0L;
    }

    @Override
    public BigDecimal getCompletionRate(Long studioId) {
        return new BigDecimal("1.00");
    }

    @Override
    public int getOnlineCount(Long studioId) {
        return 0;
    }

    @Override
    public int getFavoriteCount(Long studioId) {
        return 0;
    }

    @Override
    public int getFollowCount(Long studioId) {
        return 0;
    }
}
