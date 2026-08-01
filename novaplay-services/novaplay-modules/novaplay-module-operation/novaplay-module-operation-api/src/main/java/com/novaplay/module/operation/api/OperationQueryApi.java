package com.novaplay.module.operation.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.operation.api.dto.*;
import java.util.List;

public interface OperationQueryApi {

    List<BannerDTO> listActiveBanners(ListActiveBannersQuery query);

    PageResult<AnnouncementDTO> listAnnouncements(ListAnnouncementsQuery query);

    AnnouncementDTO getAnnouncement(GetAnnouncementQuery query);

    CampaignDTO getCampaign(GetCampaignQuery query);

    PageResult<CampaignSummaryDTO> listOnlineCampaigns(ListOnlineCampaignsQuery query);

    RecommendationSlotDTO getRecommendSlot(GetRecommendSlotQuery query);

    HomeConfigurationDTO getHomeConfiguration(GetHomeConfigurationQuery query);

    StartupPageDTO getStartupPage(GetStartupPageQuery query);

    AppVersionCheckDTO checkAppVersion(CheckAppVersionQuery query);

    SensitiveMatchDTO matchSensitiveWords(MatchSensitiveWordsQuery query);
}
