package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.module.governance.api.ReviewStatisticsApi;
import com.novaplay.module.governance.api.dto.CompanionReviewStatsDTO;
import com.novaplay.module.governance.api.dto.StudioReviewStatsDTO;
import com.novaplay.module.governance.application.assembler.ReviewAssembler;
import com.novaplay.module.governance.application.service.ReviewStatisticsApplicationService;
import com.novaplay.module.governance.domain.gateway.ReviewCacheGateway;
import com.novaplay.module.governance.domain.model.ReviewStatistics;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewStatisticsApiImpl implements ReviewStatisticsApi {

    private final ReviewCacheGateway cacheGateway;
    private final ReviewStatisticsApplicationService statisticsService;

    @Override
    public CompanionReviewStatsDTO getCompanionStats(Long companionId) {
        ReviewStatistics stats = cacheGateway.getStatistics("COMPANION", companionId)
                .orElseGet(() -> statisticsService.computeCompanionStats(companionId));
        return ReviewAssembler.toCompanionStatsDTO(stats);
    }

    @Override
    public StudioReviewStatsDTO getStudioStats(Long studioId) {
        ReviewStatistics stats = cacheGateway.getStatistics("STUDIO", studioId)
                .orElseGet(() -> statisticsService.computeStudioStats(studioId));
        return ReviewAssembler.toStudioStatsDTO(stats);
    }
}
