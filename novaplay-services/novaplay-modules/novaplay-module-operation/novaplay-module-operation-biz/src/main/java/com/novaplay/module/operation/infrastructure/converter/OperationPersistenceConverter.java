package com.novaplay.module.operation.infrastructure.converter;

import com.novaplay.module.operation.domain.enums.*;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.model.vo.*;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.*;
import java.util.List;
import java.util.stream.Collectors;

public final class OperationPersistenceConverter {
    private OperationPersistenceConverter() {}

    private static boolean isDeleted(Integer deleted) {
        return deleted != null && deleted == 1;
    }

    private static Integer deletedFlag(boolean deleted) {
        return deleted ? 1 : 0;
    }

    public static Banner toBanner(BannerDO d) {
        if (d == null) return null;
        return Banner.builder()
                .id(d.getId()).slotCode(d.getSlotCode()).title(d.getTitle()).imageUrl(d.getImageUrl())
                .linkTarget(LinkTarget.of(d.getLinkType(), d.getLinkValue()))
                .sortOrder(SortOrder.of(d.getSortOrder()))
                .timeWindow(TimeWindow.of(d.getStartAt(), d.getEndAt()))
                .status(BannerStatus.from(d.getStatus()))
                .extJson(d.getExtJson())
                .deleted(isDeleted(d.getDeleted()))
                .build();
    }

    public static BannerDO toBannerDO(Banner b) {
        BannerDO d = new BannerDO();
        d.setId(b.getId());
        d.setSlotCode(b.getSlotCode());
        d.setTitle(b.getTitle());
        d.setImageUrl(b.getImageUrl());
        if (b.getLinkTarget() != null) {
            d.setLinkType(b.getLinkTarget().getLinkType());
            d.setLinkValue(b.getLinkTarget().getLinkValue());
        }
        d.setSortOrder(b.getSortOrder() == null ? 0 : b.getSortOrder().getValue());
        if (b.getTimeWindow() != null) {
            d.setStartAt(b.getTimeWindow().getStartAt());
            d.setEndAt(b.getTimeWindow().getEndAt());
        }
        d.setStatus(b.getStatus() == null ? null : b.getStatus().name());
        d.setExtJson(b.getExtJson());
        d.setDeleted(deletedFlag(b.isDeleted()));
        return d;
    }

    public static Announcement toAnnouncement(AnnouncementDO d) {
        if (d == null) return null;
        return Announcement.builder()
                .id(d.getId()).title(d.getTitle()).content(d.getContent()).category(d.getCategory())
                .status(AnnouncementStatus.from(d.getStatus()))
                .pinned(Boolean.TRUE.equals(d.getPinned())).pinOrder(d.getPinOrder() == null ? 0 : d.getPinOrder())
                .publishedAt(d.getPublishedAt()).withdrawnAt(d.getWithdrawnAt())
                .readCount(d.getReadCount() == null ? 0L : d.getReadCount())
                .coverUrl(d.getCoverUrl()).extJson(d.getExtJson())
                .deleted(isDeleted(d.getDeleted()))
                .build();
    }

    public static AnnouncementDO toAnnouncementDO(Announcement a) {
        AnnouncementDO d = new AnnouncementDO();
        d.setId(a.getId());
        d.setTitle(a.getTitle());
        d.setContent(a.getContent());
        d.setCategory(a.getCategory());
        d.setStatus(a.getStatus() == null ? null : a.getStatus().name());
        d.setPinned(a.isPinned());
        d.setPinOrder(a.getPinOrder());
        d.setPublishedAt(a.getPublishedAt());
        d.setWithdrawnAt(a.getWithdrawnAt());
        d.setReadCount(a.getReadCount());
        d.setCoverUrl(a.getCoverUrl());
        d.setExtJson(a.getExtJson());
        d.setDeleted(deletedFlag(a.isDeleted()));
        return d;
    }

    public static Campaign toCampaign(CampaignDO d, List<CampaignRuleDO> rules, List<PrizeDO> prizes) {
        if (d == null) return null;
        Campaign.CampaignBuilder builder = Campaign.builder()
                .id(d.getId()).campaignCode(d.getCampaignCode()).title(d.getTitle())
                .description(d.getDescription()).campaignType(CampaignType.from(d.getCampaignType()))
                .coverUrl(d.getCoverUrl())
                .timeWindow(TimeWindow.of(d.getStartAt(), d.getEndAt()))
                .status(CampaignStatus.from(d.getStatus()))
                .participantCount(d.getParticipantCount() == null ? 0L : d.getParticipantCount())
                .ruleSummary(d.getRuleSummary()).extJson(d.getExtJson())
                .deleted(isDeleted(d.getDeleted()));
        if (rules != null) {
            builder.rules(rules.stream().map(OperationPersistenceConverter::toCampaignRule).collect(Collectors.toList()));
        }
        if (prizes != null) {
            builder.prizes(prizes.stream().map(OperationPersistenceConverter::toPrize).collect(Collectors.toList()));
        }
        return builder.build();
    }

    public static CampaignDO toCampaignDO(Campaign c) {
        CampaignDO d = new CampaignDO();
        d.setId(c.getId());
        d.setCampaignCode(c.getCampaignCode());
        d.setTitle(c.getTitle());
        d.setDescription(c.getDescription());
        d.setCampaignType(c.getCampaignType() == null ? null : c.getCampaignType().name());
        d.setCoverUrl(c.getCoverUrl());
        if (c.getTimeWindow() != null) {
            d.setStartAt(c.getTimeWindow().getStartAt());
            d.setEndAt(c.getTimeWindow().getEndAt());
        }
        d.setStatus(c.getStatus() == null ? null : c.getStatus().name());
        d.setParticipantCount(c.getParticipantCount());
        d.setRuleSummary(c.getRuleSummary());
        d.setExtJson(c.getExtJson());
        d.setDeleted(deletedFlag(c.isDeleted()));
        return d;
    }

    public static CampaignRule toCampaignRule(CampaignRuleDO d) {
        return CampaignRule.builder()
                .id(d.getId()).campaignId(d.getCampaignId()).ruleCode(d.getRuleCode())
                .ruleType(d.getRuleType()).ruleExprJson(d.getRuleExprJson())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .status(d.getStatus()).build();
    }

    public static Prize toPrize(PrizeDO d) {
        return Prize.builder()
                .id(d.getId()).campaignId(d.getCampaignId()).prizeCode(d.getPrizeCode())
                .prizeName(d.getPrizeName()).prizeType(d.getPrizeType())
                .prizeValueJson(d.getPrizeValueJson())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .status(d.getStatus()).build();
    }

    public static RecommendationSlot toRecommendSlot(RecommendSlotDO slot, List<RecommendItemDO> items) {
        if (slot == null) return null;
        RecommendationSlot.RecommendationSlotBuilder b = RecommendationSlot.builder()
                .id(slot.getId()).slotCode(slot.getSlotCode()).slotName(slot.getSlotName())
                .status(RecommendSlotStatus.valueOf(slot.getStatus()))
                .description(slot.getDescription()).extJson(slot.getExtJson())
                .deleted(isDeleted(slot.getDeleted()));
        if (items != null) {
            b.items(items.stream().map(OperationPersistenceConverter::toRecommendItem).collect(Collectors.toList()));
        }
        return b.build();
    }

    public static RecommendItem toRecommendItem(RecommendItemDO d) {
        TimeWindow tw = null;
        if (d.getStartAt() != null && d.getEndAt() != null) {
            tw = TimeWindow.of(d.getStartAt(), d.getEndAt());
        }
        return RecommendItem.builder()
                .id(d.getId()).slotId(d.getSlotId())
                .targetRef(TargetRef.builder().targetType(d.getTargetType()).targetId(d.getTargetId()).build())
                .title(d.getTitle()).coverUrl(d.getCoverUrl())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .timeWindow(tw).status(d.getStatus()).extJson(d.getExtJson())
                .build();
    }

    public static HomeConfiguration toHomeConfig(HomeConfigurationDO d, List<HomeModuleDO> modules) {
        if (d == null) return null;
        HomeConfiguration.HomeConfigurationBuilder b = HomeConfiguration.builder()
                .id(d.getId()).channel(d.getChannel()).configName(d.getConfigName())
                .status(HomeConfigStatus.valueOf(d.getStatus()))
                .tabConfigJson(d.getTabConfigJson()).feedConfigJson(d.getFeedConfigJson())
                .decorationJson(d.getDecorationJson()).publishedAt(d.getPublishedAt())
                .extJson(d.getExtJson()).deleted(isDeleted(d.getDeleted()));
        if (modules != null) {
            b.modules(modules.stream().map(m -> HomeModule.builder()
                    .id(m.getId()).configId(m.getConfigId()).moduleCode(m.getModuleCode())
                    .moduleType(m.getModuleType()).title(m.getTitle())
                    .sortOrder(m.getSortOrder() == null ? 0 : m.getSortOrder())
                    .visible(Boolean.TRUE.equals(m.getVisible())).moduleJson(m.getModuleJson())
                    .build()).collect(Collectors.toList()));
        }
        return b.build();
    }

    public static StartupPage toStartupPage(StartupPageDO d) {
        if (d == null) return null;
        return StartupPage.builder()
                .id(d.getId()).platform(d.getPlatform()).title(d.getTitle())
                .mediaUrl(d.getMediaUrl()).mediaType(d.getMediaType())
                .displaySeconds(d.getDisplaySeconds() == null ? 3 : d.getDisplaySeconds())
                .skipSeconds(d.getSkipSeconds() == null ? 3 : d.getSkipSeconds())
                .linkTarget(LinkTarget.of(d.getLinkType(), d.getLinkValue()))
                .timeWindow(TimeWindow.of(d.getStartAt(), d.getEndAt()))
                .status(d.getStatus()).sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .extJson(d.getExtJson()).deleted(isDeleted(d.getDeleted()))
                .build();
    }

    public static SensitiveWord toSensitiveWord(SensitiveWordDO d) {
        if (d == null) return null;
        return SensitiveWord.builder()
                .id(d.getId()).word(d.getWord()).wordNormalized(d.getWordNormalized())
                .category(d.getCategory()).level(d.getLevel())
                .status(SensitiveWordStatus.valueOf(d.getStatus()))
                .source(d.getSource()).extJson(d.getExtJson())
                .deleted(isDeleted(d.getDeleted()))
                .build();
    }

    public static AppVersion toAppVersion(AppVersionDO d) {
        if (d == null) return null;
        return AppVersion.builder()
                .id(d.getId()).platform(d.getPlatform()).versionName(d.getVersionName())
                .versionCode(d.getVersionCode() == null ? 0 : d.getVersionCode())
                .releaseChannel(d.getReleaseChannel())
                .status(AppVersionStatus.valueOf(d.getStatus()))
                .forceUpdate(Boolean.TRUE.equals(d.getForceUpdate()))
                .minSupportVersionCode(d.getMinSupportVersionCode())
                .downloadUrl(d.getDownloadUrl())
                .grayRatio(d.getGrayRatio() == null ? 0 : d.getGrayRatio())
                .releaseNotes(d.getReleaseNotes()).publishedAt(d.getPublishedAt())
                .extJson(d.getExtJson()).deleted(isDeleted(d.getDeleted()))
                .build();
    }

    public static OperationOutboxEvent toOutbox(OperationOutboxEventDO d) {
        return OperationOutboxEvent.builder()
                .id(d.getId()).eventId(d.getEventId()).eventType(d.getEventType())
                .routingKey(d.getRoutingKey()).payloadJson(d.getPayloadJson())
                .status(OutboxStatus.valueOf(d.getStatus()))
                .retryCount(d.getRetryCount() == null ? 0 : d.getRetryCount())
                .nextRetryAt(d.getNextRetryAt()).sentAt(d.getSentAt())
                .errorMessage(d.getErrorMessage()).build();
    }

    public static OperationOutboxEventDO toOutboxDO(OperationOutboxEvent e) {
        OperationOutboxEventDO d = new OperationOutboxEventDO();
        d.setId(e.getId());
        d.setEventId(e.getEventId());
        d.setEventType(e.getEventType());
        d.setRoutingKey(e.getRoutingKey());
        d.setPayloadJson(e.getPayloadJson());
        d.setStatus(e.getStatus() == null ? null : e.getStatus().name());
        d.setRetryCount(e.getRetryCount());
        d.setNextRetryAt(e.getNextRetryAt());
        d.setSentAt(e.getSentAt());
        d.setErrorMessage(e.getErrorMessage());
        return d;
    }
}
