package com.novaplay.module.governance.api;

import com.novaplay.module.governance.api.dto.CompanionReviewStatsDTO;
import com.novaplay.module.governance.api.dto.StudioReviewStatsDTO;

public interface ReviewStatisticsApi {
    CompanionReviewStatsDTO getCompanionStats(Long companionId);
    StudioReviewStatsDTO getStudioStats(Long studioId);
}
