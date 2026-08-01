package com.novaplay.module.operation.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.application.service.OperationQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationQueryApiImpl implements OperationQueryApi {
    private final OperationQueryApplicationService queryService;

    @Override public List<BannerDTO> listActiveBanners(ListActiveBannersQuery query) { return queryService.listActiveBanners(query); }
    @Override public PageResult<AnnouncementDTO> listAnnouncements(ListAnnouncementsQuery query) { return queryService.listAnnouncements(query); }
    @Override public AnnouncementDTO getAnnouncement(GetAnnouncementQuery query) { return queryService.getAnnouncement(query); }
    @Override public CampaignDTO getCampaign(GetCampaignQuery query) { return queryService.getCampaign(query); }
    @Override public PageResult<CampaignSummaryDTO> listOnlineCampaigns(ListOnlineCampaignsQuery query) { return queryService.listOnlineCampaigns(query); }
    @Override public RecommendationSlotDTO getRecommendSlot(GetRecommendSlotQuery query) { return queryService.getRecommendSlot(query); }
    @Override public HomeConfigurationDTO getHomeConfiguration(GetHomeConfigurationQuery query) { return queryService.getHomeConfiguration(query); }
    @Override public StartupPageDTO getStartupPage(GetStartupPageQuery query) { return queryService.getStartupPage(query); }
    @Override public AppVersionCheckDTO checkAppVersion(CheckAppVersionQuery query) { return queryService.checkAppVersion(query); }
    @Override public SensitiveMatchDTO matchSensitiveWords(MatchSensitiveWordsQuery query) { return queryService.matchSensitiveWords(query); }
}
