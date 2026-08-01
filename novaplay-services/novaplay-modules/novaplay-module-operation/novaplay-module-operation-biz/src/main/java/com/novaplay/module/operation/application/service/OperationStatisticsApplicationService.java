package com.novaplay.module.operation.application.service;

import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.domain.repository.AnnouncementRepository;
import com.novaplay.module.operation.domain.repository.CampaignRepository;
import com.novaplay.module.operation.domain.service.AnnouncementDomainService;
import com.novaplay.module.operation.domain.service.CampaignDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationStatisticsApplicationService {
    private final CampaignRepository campaignRepository;
    private final CampaignDomainService campaignDomainService;
    private final AnnouncementRepository announcementRepository;
    private final AnnouncementDomainService announcementDomainService;

    public CampaignStatisticsDTO getCampaignStatistics(GetCampaignStatisticsQuery query) {
        var campaign = campaignDomainService.require(query.getCampaignId());
        CampaignStatisticsDTO dto = new CampaignStatisticsDTO();
        dto.setCampaignId(campaign.getId());
        dto.setParticipantCount(campaign.getParticipantCount());
        dto.setRewardedCount(0L);
        return dto;
    }

    public AnnouncementReadStatsDTO getAnnouncementReadStatistics(GetAnnouncementReadStatisticsQuery query) {
        var announcement = announcementDomainService.require(query.getAnnouncementId());
        AnnouncementReadStatsDTO dto = new AnnouncementReadStatsDTO();
        dto.setAnnouncementId(announcement.getId());
        dto.setReadCount(announcement.getReadCount());
        dto.setUniqueReaders(announcement.getReadCount());
        return dto;
    }

    public BannerStatsDTO getBannerExposureStatistics(GetBannerExposureStatisticsQuery query) {
        BannerStatsDTO dto = new BannerStatsDTO();
        dto.setBannerId(query.getBannerId());
        dto.setExposureCount(0L);
        dto.setClickCount(0L);
        return dto;
    }
}
