package com.novaplay.module.order.infrastructure.api;

import com.novaplay.module.order.api.OrderStatisticsApi;
import com.novaplay.module.order.api.dto.OrderStatisticsDTO;
import com.novaplay.module.order.application.service.OrderQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderStatisticsApiImpl implements OrderStatisticsApi {

    private final OrderQueryApplicationService queryApplicationService;

    @Override
    public OrderStatisticsDTO getUserStatistics(Long userId) {
        return queryApplicationService.getUserStatistics(userId);
    }

    @Override
    public OrderStatisticsDTO getCompanionStatistics(Long companionId) {
        return queryApplicationService.getCompanionStatistics(companionId);
    }

    @Override
    public OrderStatisticsDTO getStudioStatistics(Long studioId) {
        return queryApplicationService.getStudioStatistics(studioId);
    }
}
