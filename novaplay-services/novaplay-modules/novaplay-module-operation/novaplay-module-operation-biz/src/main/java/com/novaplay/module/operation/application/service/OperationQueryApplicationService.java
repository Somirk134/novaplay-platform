package com.novaplay.module.operation.application.service;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.application.assembler.OperationAssembler;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.repository.*;
import com.novaplay.module.operation.domain.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationQueryApplicationService {
    private final BannerRepository bannerRepository;
    private final AnnouncementRepository announcementRepository;
    private final CampaignRepository campaignRepository;
    private final RecommendationSlotRepository recommendationSlotRepository;
    private final HomeConfigurationRepository homeConfigurationRepository;
    private final StartupPageRepository startupPageRepository;
    private final AppVersionRepository appVersionRepository;
    private final SensitiveWordRepository sensitiveWordRepository;
    private final OperationCacheGateway cacheGateway;
    private final HomeConfigurationDomainService homeConfigurationDomainService;

    public List<BannerDTO> listActiveBanners(ListActiveBannersQuery query) {
        String slot = query.getSlot();
        return cacheGateway.getBanners(slot).map(list -> list.stream().map(OperationAssembler::toBannerDTO).collect(Collectors.toList()))
                .orElseGet(() -> {
                    List<Banner> banners = bannerRepository.findActiveBySlot(slot);
                    cacheGateway.putBanners(slot, banners);
                    return banners.stream().map(OperationAssembler::toBannerDTO).collect(Collectors.toList());
                });
    }

    public PageResult<AnnouncementDTO> listAnnouncements(ListAnnouncementsQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        String scope = query.getCategory() == null ? "ALL" : query.getCategory();
        List<AnnouncementDTO> list = announcementRepository.findPublished(query.getCategory(), offset, size)
                .stream().map(OperationAssembler::toAnnouncementDTO).collect(Collectors.toList());
        long total = announcementRepository.countPublished(query.getCategory());
        return PageResult.of(list, total, page, size);
    }

    public AnnouncementDTO getAnnouncement(GetAnnouncementQuery query) {
        Announcement announcement = announcementRepository.findById(query.getAnnouncementId()).orElseThrow();
        return OperationAssembler.toAnnouncementDTO(announcement);
    }

    public CampaignDTO getCampaign(GetCampaignQuery query) {
        return cacheGateway.getCampaign(query.getCampaignCode())
                .map(OperationAssembler::toCampaignDTO)
                .orElseGet(() -> {
                    Campaign campaign = campaignRepository.findByCode(query.getCampaignCode()).orElseThrow();
                    cacheGateway.putCampaign(query.getCampaignCode(), campaign);
                    return OperationAssembler.toCampaignDTO(campaign);
                });
    }

    public PageResult<CampaignSummaryDTO> listOnlineCampaigns(ListOnlineCampaignsQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<CampaignSummaryDTO> list = campaignRepository.findOnline(offset, size).stream()
                .map(OperationAssembler::toCampaignSummaryDTO).collect(Collectors.toList());
        return PageResult.of(list, campaignRepository.countOnline(), page, size);
    }

    public RecommendationSlotDTO getRecommendSlot(GetRecommendSlotQuery query) {
        return cacheGateway.getRecommendSlot(query.getSlotCode())
                .map(OperationAssembler::toRecommendSlotDTO)
                .orElseGet(() -> {
                    RecommendationSlot slot = recommendationSlotRepository.findBySlotCode(query.getSlotCode()).orElseThrow();
                    cacheGateway.putRecommendSlot(query.getSlotCode(), slot);
                    return OperationAssembler.toRecommendSlotDTO(slot);
                });
    }

    public HomeConfigurationDTO getHomeConfiguration(GetHomeConfigurationQuery query) {
        String channel = query.getChannel() == null ? "APP" : query.getChannel();
        return cacheGateway.getHome(channel)
                .map(OperationAssembler::toHomeConfigDTO)
                .orElseGet(() -> {
                    HomeConfiguration config = homeConfigurationDomainService.requirePublished(channel);
                    cacheGateway.putHome(channel, config);
                    return OperationAssembler.toHomeConfigDTO(config);
                });
    }

    public StartupPageDTO getStartupPage(GetStartupPageQuery query) {
        List<StartupPage> pages = cacheGateway.getStartup(query.getPlatform())
                .orElseGet(() -> {
                    List<StartupPage> list = startupPageRepository.findActiveByPlatform(query.getPlatform());
                    cacheGateway.putStartup(query.getPlatform(), list);
                    return list;
                });
        return pages.isEmpty() ? null : OperationAssembler.toStartupPageDTO(pages.get(0));
    }

    public AppVersionCheckDTO checkAppVersion(CheckAppVersionQuery query) {
        AppVersion latest = cacheGateway.getVersion(query.getPlatform())
                .orElseGet(() -> {
                    AppVersion v = appVersionRepository.findLatestEffective(query.getPlatform()).orElse(null);
                    if (v != null) cacheGateway.putVersion(query.getPlatform(), v);
                    return v;
                });
        int current = query.getCurrentVersionCode() == null ? 0 : query.getCurrentVersionCode();
        return OperationAssembler.toVersionCheckDTO(latest, current);
    }

    public SensitiveMatchDTO matchSensitiveWords(MatchSensitiveWordsQuery query) {
        List<SensitiveWord> words = cacheGateway.getSensitiveDict()
                .orElseGet(() -> {
                    List<SensitiveWord> list = sensitiveWordRepository.findEnabled();
                    cacheGateway.putSensitiveDict(list);
                    return list;
                });
        return OperationAssembler.match(words, query.getText());
    }
}
