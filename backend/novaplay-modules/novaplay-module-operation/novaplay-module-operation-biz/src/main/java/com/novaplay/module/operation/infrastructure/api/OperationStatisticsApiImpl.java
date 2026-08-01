package com.novaplay.module.operation.infrastructure.api;

import com.novaplay.module.operation.api.OperationStatisticsApi;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.application.service.OperationStatisticsApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationStatisticsApiImpl implements OperationStatisticsApi {
    private final OperationStatisticsApplicationService statisticsService;

    @Override public CampaignStatisticsDTO getCampaignStatistics(GetCampaignStatisticsQuery query) { return statisticsService.getCampaignStatistics(query); }
    @Override public AnnouncementReadStatsDTO getAnnouncementReadStatistics(GetAnnouncementReadStatisticsQuery query) { return statisticsService.getAnnouncementReadStatistics(query); }
    @Override public BannerStatsDTO getBannerExposureStatistics(GetBannerExposureStatisticsQuery query) { return statisticsService.getBannerExposureStatistics(query); }
}
