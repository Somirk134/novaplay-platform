# Final part - application services, API, controllers, config, tests, pom, write

add_main("application/service/BannerApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.event.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.model.BannerFactory;
import com.novaplay.module.operation.domain.repository.BannerRepository;
import com.novaplay.module.operation.domain.service.BannerDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
{P}
@RequiredArgsConstructor
public class BannerApplicationService {
    private final BannerRepository bannerRepository;
    private final BannerDomainService bannerDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateBannerCommand command) {
        Banner banner = BannerFactory.create(command.getSlotCode(), command.getTitle(), command.getImageUrl(),
                command.getLink() == null ? "NONE" : command.getLink().getLinkType(),
                command.getLink() == null ? null : command.getLink().getLinkValue(),
                command.getTimeWindow().getStartAt(), command.getTimeWindow().getEndAt(),
                command.getSortOrder());
        banner = bannerRepository.save(banner);
        eventPublisher.publish(new BannerCreatedEvent(banner.getId(), banner.getSlotCode()));
        enqueueChanged(banner);
        cacheGateway.evictBanner(banner.getSlotCode());
        return banner.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(UpdateBannerCommand command) {
        Banner banner = bannerDomainService.require(command.getBannerId());
        banner.update(command.getTitle(), command.getImageUrl(), null, null, null);
        bannerRepository.update(banner);
        eventPublisher.publish(new BannerUpdatedEvent(banner.getId(), banner.getSlotCode()));
        enqueueChanged(banner);
        cacheGateway.evictBanner(banner.getSlotCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void publish(PublishBannerCommand command) {
        Banner banner = bannerDomainService.require(command.getBannerId());
        banner.publish();
        bannerRepository.update(banner);
        eventPublisher.publish(new BannerEnabledEvent(banner.getId(), banner.getSlotCode()));
        enqueueChanged(banner);
        cacheGateway.evictBanner(banner.getSlotCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void unpublish(UnpublishBannerCommand command) {
        Banner banner = bannerDomainService.require(command.getBannerId());
        banner.unpublish();
        bannerRepository.update(banner);
        eventPublisher.publish(new BannerDisabledEvent(banner.getId(), banner.getSlotCode()));
        enqueueChanged(banner);
        cacheGateway.evictBanner(banner.getSlotCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void reorder(ReorderBannerCommand command) {
        List<Banner> banners = bannerRepository.findBySlot(command.getSlotCode());
        for (int i = 0; i < command.getOrderedIds().size(); i++) {
            Long id = command.getOrderedIds().get(i);
            final int order = i;
            banners.stream().filter(b -> b.getId().equals(id)).findFirst().ifPresent(b -> {
                b.update(null, null, null, null, com.novaplay.module.operation.domain.model.vo.SortOrder.of(order));
                bannerRepository.update(b);
            });
        }
        cacheGateway.evictBanner(command.getSlotCode());
    }

    private void enqueueChanged(Banner banner) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("bannerId", banner.getId());
        payload.put("slotCode", banner.getSlotCode());
        payload.put("status", banner.getStatus().name());
        outboxService.enqueue("BannerChanged", OperationEventTopics.BANNER_CHANGED, payload);
    }
}
"""))

add_main("application/service/AnnouncementApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.event.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.Announcement;
import com.novaplay.module.operation.domain.model.AnnouncementFactory;
import com.novaplay.module.operation.domain.repository.AnnouncementRepository;
import com.novaplay.module.operation.domain.service.AnnouncementDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
{P}
@RequiredArgsConstructor
public class AnnouncementApplicationService {
    private static final int PIN_MAX = 3;
    private final AnnouncementRepository announcementRepository;
    private final AnnouncementDomainService announcementDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long publish(PublishAnnouncementCommand command) {
        Announcement announcement = AnnouncementFactory.createDraft(
                command.getTitle(), command.getContent(), command.getCategory(), command.getCoverUrl());
        if (Boolean.TRUE.equals(command.getPinned())) {
            announcementDomainService.assertPinLimit(command.getCategory(), PIN_MAX);
            announcement.pin(true, 0);
        }
        announcement.publish(LocalDateTime.now(clock));
        announcement = announcementRepository.save(announcement);
        eventPublisher.publish(new AnnouncementPublishedEvent(announcement.getId(), announcement.getCategory()));
        enqueueChanged(announcement);
        evict(announcement.getCategory());
        return announcement.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void withdraw(WithdrawAnnouncementCommand command) {
        Announcement announcement = announcementDomainService.require(command.getAnnouncementId());
        announcement.withdraw(LocalDateTime.now(clock));
        announcementRepository.update(announcement);
        eventPublisher.publish(new AnnouncementWithdrawnEvent(announcement.getId()));
        enqueueChanged(announcement);
        evict(announcement.getCategory());
    }

    @Transactional(rollbackFor = Exception.class)
    public void pin(PinAnnouncementCommand command) {
        Announcement announcement = announcementDomainService.require(command.getAnnouncementId());
        if (Boolean.TRUE.equals(command.getPinned())) {
            announcementDomainService.assertPinLimit(announcement.getCategory(), PIN_MAX);
        }
        announcement.pin(Boolean.TRUE.equals(command.getPinned()), 0);
        announcementRepository.update(announcement);
        enqueueChanged(announcement);
        evict(announcement.getCategory());
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordRead(RecordAnnouncementReadCommand command) {
        Announcement announcement = announcementDomainService.require(command.getAnnouncementId());
        if (!announcementRepository.existsRead(command.getAnnouncementId(), command.getUserId())) {
            announcementRepository.saveRead(command.getAnnouncementId(), command.getUserId());
            announcement.recordRead();
            announcementRepository.update(announcement);
            eventPublisher.publish(new AnnouncementReadEvent(announcement.getId(), command.getUserId()));
        }
    }

    private void enqueueChanged(Announcement announcement) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("announcementId", announcement.getId());
        payload.put("status", announcement.getStatus().name());
        payload.put("pinned", announcement.isPinned());
        outboxService.enqueue("AnnouncementChanged", OperationEventTopics.ANNOUNCEMENT_CHANGED, payload);
    }

    private void evict(String category) {
        cacheGateway.evictAnnouncement(category);
        cacheGateway.evictAnnouncement("ALL");
    }
}
"""))

add_main("application/service/CampaignApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.event.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.repository.CampaignRepository;
import com.novaplay.module.operation.domain.service.CampaignDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
{P}
@RequiredArgsConstructor
public class CampaignApplicationService {
    private final CampaignRepository campaignRepository;
    private final CampaignDomainService campaignDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateCampaignCommand command) {
        if (campaignRepository.existsByCode(command.getCampaignCode())) {
            throw new BusinessException(OperationErrorCode.DUPLICATE_CAMPAIGN_CODE);
        }
        Campaign campaign = CampaignFactory.create(command.getCampaignCode(), command.getTitle(),
                command.getDescription(), command.getCampaignType(), command.getCoverUrl(),
                command.getTimeWindow().getStartAt(), command.getTimeWindow().getEndAt());
        if (command.getRules() != null) {
            for (CampaignRuleDTO r : command.getRules()) {
                campaign.addRule(CampaignRule.builder()
                        .ruleCode(r.getRuleCode()).ruleType(r.getRuleType())
                        .ruleExprJson(r.getRuleExprJson()).sortOrder(r.getSortOrder() == null ? 0 : r.getSortOrder())
                        .status(r.getStatus()).build());
            }
        }
        if (command.getPrizes() != null) {
            for (PrizeDTO p : command.getPrizes()) {
                campaign.addPrize(Prize.builder()
                        .prizeCode(p.getPrizeCode()).prizeName(p.getPrizeName()).prizeType(p.getPrizeType())
                        .prizeValueJson(p.getPrizeValueJson()).sortOrder(p.getSortOrder() == null ? 0 : p.getSortOrder())
                        .status(p.getStatus()).build());
            }
        }
        campaign = campaignRepository.save(campaign);
        eventPublisher.publish(new CampaignCreatedEvent(campaign.getId(), campaign.getCampaignCode()));
        enqueueChanged(campaign);
        evict(campaign.getCampaignCode());
        return campaign.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void online(OnlineCampaignCommand command) {
        Campaign campaign = campaignDomainService.require(command.getCampaignId());
        campaign.online();
        campaignRepository.update(campaign);
        eventPublisher.publish(new CampaignPublishedEvent(campaign.getId(), campaign.getCampaignCode()));
        enqueueChanged(campaign);
        evict(campaign.getCampaignCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void offline(OfflineCampaignCommand command) {
        Campaign campaign = campaignDomainService.require(command.getCampaignId());
        campaign.offline();
        campaignRepository.update(campaign);
        enqueueChanged(campaign);
        evict(campaign.getCampaignCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordParticipation(Long campaignId, Long userId, String source, LocalDateTime now) {
        Campaign campaign = campaignDomainService.require(campaignId);
        campaign.join(userId, source, now);
        campaignRepository.update(campaign);
        eventPublisher.publish(new CampaignStartedEvent(campaign.getId(), campaign.getCampaignCode()));
    }

    private void enqueueChanged(Campaign campaign) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("campaignId", campaign.getId());
        payload.put("campaignCode", campaign.getCampaignCode());
        payload.put("status", campaign.getStatus().name());
        outboxService.enqueue("CampaignChanged", OperationEventTopics.CAMPAIGN_CHANGED, payload);
    }

    private void evict(String code) {
        cacheGateway.evictCampaign(code);
        cacheGateway.evictCampaignList("ONLINE");
    }
}
"""))

add_main("application/service/RecommendationApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.event.RecommendationSlotChangedEvent;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.model.vo.TargetRef;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import com.novaplay.module.operation.domain.repository.RecommendationSlotRepository;
import com.novaplay.module.operation.domain.service.RecommendationSlotDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
{P}
@RequiredArgsConstructor
public class RecommendationApplicationService {
    private final RecommendationSlotRepository slotRepository;
    private final RecommendationSlotDomainService slotDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public void upsertItems(UpsertRecommendItemsCommand command) {
        RecommendationSlot slot = slotRepository.findBySlotCode(command.getSlotCode())
                .orElseGet(() -> slotRepository.save(
                        RecommendationSlotFactory.create(command.getSlotCode(), command.getSlotCode())));
        List<RecommendItem> items = new ArrayList<>();
        if (command.getItems() != null) {
            for (RecommendItemUpsertDTO dto : command.getItems()) {
                TimeWindow tw = dto.getTimeWindow() == null ? null :
                        TimeWindow.of(dto.getTimeWindow().getStartAt(), dto.getTimeWindow().getEndAt());
                items.add(RecommendItem.builder()
                        .slotId(slot.getId())
                        .targetRef(TargetRef.builder().targetType(dto.getTargetType()).targetId(dto.getTargetId()).build())
                        .title(dto.getTitle()).coverUrl(dto.getCoverUrl())
                        .sortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder())
                        .timeWindow(tw).status(dto.getStatus()).build());
            }
        }
        slot.replaceItems(items);
        slotRepository.update(slot);
        eventPublisher.publish(new RecommendationSlotChangedEvent(slot.getSlotCode()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("slotCode", slot.getSlotCode());
        outboxService.enqueue("RecommendationChanged", OperationEventTopics.RECOMMENDATION_CHANGED, payload);
        cacheGateway.evictRecommend(slot.getSlotCode());
    }
}
"""))

add_main("application/service/HomeConfigurationApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.event.HomeConfigurationPublishedEvent;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.HomeConfiguration;
import com.novaplay.module.operation.domain.model.HomeConfigurationFactory;
import com.novaplay.module.operation.domain.model.HomeModule;
import com.novaplay.module.operation.domain.repository.HomeConfigurationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
{P}
@RequiredArgsConstructor
public class HomeConfigurationApplicationService {
    private final HomeConfigurationRepository homeConfigurationRepository;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long publish(PublishHomeConfigurationCommand command) {
        homeConfigurationRepository.unpublishChannel(command.getChannel());
        HomeConfiguration config = HomeConfigurationFactory.createDraft(command.getChannel(), command.getConfigName());
        config = HomeConfiguration.builder()
                .channel(command.getChannel()).configName(command.getConfigName())
                .status(com.novaplay.module.operation.domain.enums.HomeConfigStatus.DRAFT)
                .tabConfigJson(command.getTabConfigJson()).feedConfigJson(command.getFeedConfigJson())
                .decorationJson(command.getDecorationJson()).deleted(false)
                .modules(command.getModules() == null ? List.of() : command.getModules().stream()
                        .map(m -> HomeModule.builder().moduleCode(m.getModuleCode()).moduleType(m.getModuleType())
                                .title(m.getTitle()).sortOrder(m.getSortOrder() == null ? 0 : m.getSortOrder())
                                .visible(m.getVisible() == null || m.getVisible()).moduleJson(m.getModuleJson()).build())
                        .collect(Collectors.toList()))
                .build();
        config.publish(LocalDateTime.now(clock));
        config = homeConfigurationRepository.save(config);
        eventPublisher.publish(new HomeConfigurationPublishedEvent(config.getChannel(), config.getId()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("channel", config.getChannel());
        outboxService.enqueue("HomeConfigurationChanged", OperationEventTopics.HOME_CHANGED, payload);
        cacheGateway.evictHome(config.getChannel());
        return config.getId();
    }
}
"""))

add_main("application/service/SensitiveWordApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.api.dto.ImportResultDTO;
import com.novaplay.module.operation.api.dto.ImportSensitiveWordsCommand;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.event.SensitiveWordDictionaryChangedEvent;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.SensitiveWord;
import com.novaplay.module.operation.domain.model.SensitiveWordFactory;
import com.novaplay.module.operation.domain.repository.SensitiveWordRepository;
import com.novaplay.module.operation.domain.service.SensitiveWordDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
{P}
@RequiredArgsConstructor
public class SensitiveWordApplicationService {
    private final SensitiveWordRepository sensitiveWordRepository;
    private final SensitiveWordDomainService sensitiveWordDomainService;
    private final OperationCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public ImportResultDTO importWords(ImportSensitiveWordsCommand command) {
        ImportResultDTO result = new ImportResultDTO();
        result.setSuccessCount(0);
        result.setFailCount(0);
        result.setFailReasons(new ArrayList<>());
        if (command.getWords() == null) return result;
        List<SensitiveWord> batch = new ArrayList<>();
        for (String word : command.getWords()) {
            try {
                SensitiveWord sw = SensitiveWordFactory.create(word, command.getCategory(), command.getLevel());
                if (sensitiveWordRepository.findByNormalized(sw.getWordNormalized(), sw.getCategory()).isPresent()) {
                    throw new BusinessException(OperationErrorCode.DUPLICATE_SENSITIVE_WORD);
                }
                batch.add(sw);
                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception ex) {
                result.setFailCount(result.getFailCount() + 1);
                result.getFailReasons().add(word + ": " + ex.getMessage());
            }
        }
        sensitiveWordRepository.saveBatch(batch);
        eventPublisher.publish(new SensitiveWordDictionaryChangedEvent(batch.size()));
        cacheGateway.evictSensitiveDict();
        return result;
    }
}
"""))

add_main("application/service/AppVersionApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.event.AppVersionChangedEvent;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.AppVersion;
import com.novaplay.module.operation.domain.model.AppVersionFactory;
import com.novaplay.module.operation.domain.repository.AppVersionRepository;
import com.novaplay.module.operation.domain.service.AppVersionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
{P}
@RequiredArgsConstructor
public class AppVersionApplicationService {
    private final AppVersionRepository appVersionRepository;
    private final AppVersionDomainService appVersionDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateAppVersionCommand command) {
        if (appVersionRepository.existsByPlatformAndCode(command.getPlatform(), command.getVersionCode())) {
            throw new BusinessException(OperationErrorCode.DUPLICATE_APP_VERSION);
        }
        AppVersion version = AppVersionFactory.create(command.getPlatform(), command.getVersionName(),
                command.getVersionCode(), command.getReleaseChannel(),
                Boolean.TRUE.equals(command.getForceUpdate()), command.getMinSupportVersionCode(),
                command.getDownloadUrl(), command.getGrayRatio() == null ? 0 : command.getGrayRatio(),
                command.getReleaseNotes());
        version = appVersionRepository.save(version);
        enqueueChanged(version);
        cacheGateway.evictVersion(version.getPlatform());
        return version.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void grayRelease(GrayReleaseVersionCommand command) {
        AppVersion version = appVersionDomainService.require(command.getVersionId());
        version.grayRelease(command.getGrayRatio() == null ? 0 : command.getGrayRatio(), LocalDateTime.now(clock));
        appVersionRepository.update(version);
        eventPublisher.publish(new AppVersionChangedEvent(version.getPlatform(), version.getId()));
        enqueueChanged(version);
        cacheGateway.evictVersion(version.getPlatform());
    }

    @Transactional(rollbackFor = Exception.class)
    public void fullRelease(FullReleaseVersionCommand command) {
        AppVersion version = appVersionDomainService.require(command.getVersionId());
        version.fullRelease(LocalDateTime.now(clock));
        appVersionRepository.update(version);
        eventPublisher.publish(new AppVersionChangedEvent(version.getPlatform(), version.getId()));
        enqueueChanged(version);
        cacheGateway.evictVersion(version.getPlatform());
    }

    private void enqueueChanged(AppVersion version) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("platform", version.getPlatform());
        payload.put("versionName", version.getVersionName());
        payload.put("channel", version.getReleaseChannel());
        outboxService.enqueue("VersionChanged", OperationEventTopics.VERSION_CHANGED, payload);
    }
}
"""))

add_main("application/service/OperationQueryApplicationService.java", J("""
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
{P}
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
"""))

add_main("application/service/OperationStatisticsApplicationService.java", J("""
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
{P}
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
"""))

add_main("application/service/OperationApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.module.operation.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
{P}
@RequiredArgsConstructor
public class OperationApplicationService {
    private final BannerApplicationService bannerApplicationService;
    private final AnnouncementApplicationService announcementApplicationService;
    private final CampaignApplicationService campaignApplicationService;
    private final RecommendationApplicationService recommendationApplicationService;
    private final HomeConfigurationApplicationService homeConfigurationApplicationService;
    private final SensitiveWordApplicationService sensitiveWordApplicationService;
    private final AppVersionApplicationService appVersionApplicationService;

    public Long createBanner(CreateBannerCommand command) { return bannerApplicationService.create(command); }
    public void updateBanner(UpdateBannerCommand command) { bannerApplicationService.update(command); }
    public void publishBanner(PublishBannerCommand command) { bannerApplicationService.publish(command); }
    public void unpublishBanner(UnpublishBannerCommand command) { bannerApplicationService.unpublish(command); }
    public void reorderBanners(ReorderBannerCommand command) { bannerApplicationService.reorder(command); }
    public Long publishAnnouncement(PublishAnnouncementCommand command) { return announcementApplicationService.publish(command); }
    public void withdrawAnnouncement(WithdrawAnnouncementCommand command) { announcementApplicationService.withdraw(command); }
    public void pinAnnouncement(PinAnnouncementCommand command) { announcementApplicationService.pin(command); }
    public void recordAnnouncementRead(RecordAnnouncementReadCommand command) { announcementApplicationService.recordRead(command); }
    public Long createCampaign(CreateCampaignCommand command) { return campaignApplicationService.create(command); }
    public void onlineCampaign(OnlineCampaignCommand command) { campaignApplicationService.online(command); }
    public void offlineCampaign(OfflineCampaignCommand command) { campaignApplicationService.offline(command); }
    public void upsertRecommendItems(UpsertRecommendItemsCommand command) { recommendationApplicationService.upsertItems(command); }
    public Long publishHomeConfiguration(PublishHomeConfigurationCommand command) { return homeConfigurationApplicationService.publish(command); }
    public ImportResultDTO importSensitiveWords(ImportSensitiveWordsCommand command) { return sensitiveWordApplicationService.importWords(command); }
    public Long createAppVersion(CreateAppVersionCommand command) { return appVersionApplicationService.create(command); }
    public void grayReleaseVersion(GrayReleaseVersionCommand command) { appVersionApplicationService.grayRelease(command); }
    public void fullReleaseVersion(FullReleaseVersionCommand command) { appVersionApplicationService.fullRelease(command); }
}
"""))

exec(open(Path(__file__).with_name("_generate_operation_biz_rest5.py"), encoding="utf-8").read())
