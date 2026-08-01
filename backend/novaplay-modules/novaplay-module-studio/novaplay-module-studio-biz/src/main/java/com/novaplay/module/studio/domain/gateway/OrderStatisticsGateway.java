package com.novaplay.module.studio.domain.gateway;

import java.math.BigDecimal;

public interface OrderStatisticsGateway {
    long getOrderCount(Long studioId);
    long getTotalAmount(Long studioId);
    BigDecimal getCompletionRate(Long studioId);
    int getOnlineCount(Long studioId);
    int getFavoriteCount(Long studioId);
    int getFollowCount(Long studioId);
}
