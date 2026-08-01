package com.novaplay.module.operation.api;

import com.novaplay.module.operation.api.dto.*;

public interface OperationStatisticsApi {

    CampaignStatisticsDTO getCampaignStatistics(GetCampaignStatisticsQuery query);

    AnnouncementReadStatsDTO getAnnouncementReadStatistics(GetAnnouncementReadStatisticsQuery query);

    BannerStatsDTO getBannerExposureStatistics(GetBannerExposureStatisticsQuery query);
}
