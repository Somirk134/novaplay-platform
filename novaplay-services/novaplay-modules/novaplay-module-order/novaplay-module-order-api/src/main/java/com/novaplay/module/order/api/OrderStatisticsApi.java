package com.novaplay.module.order.api;

import com.novaplay.module.order.api.dto.OrderStatisticsDTO;

/**
 * Published statistics API of the order domain.
 */
public interface OrderStatisticsApi {

    OrderStatisticsDTO getUserStatistics(Long userId);

    OrderStatisticsDTO getCompanionStatistics(Long companionId);

    OrderStatisticsDTO getStudioStatistics(Long studioId);
}
