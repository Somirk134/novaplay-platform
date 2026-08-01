package com.novaplay.module.operation.application.assembler;

import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.domain.model.*;
import java.util.List;
import java.util.stream.Collectors;

public final class OperationAssembler {
    private OperationAssembler() {}

    public static BannerDTO toBannerDTO(Banner b) {
        BannerDTO dto = new BannerDTO();
        dto.setBannerId(b.getId());
        dto.setSlotCode(b.getSlotCode());
        dto.setTitle(b.getTitle());
        dto.setImageUrl(b.getImageUrl());
        if (b.getLinkTarget() != null) {
            dto.setLinkType(b.getLinkTarget().getLinkType());
            dto.setLinkValue(b.getLinkTarget().getLinkValue());
        }
        dto.setSortOrder(b.getSortOrder() == null ? 0 : b.getSortOrder().getValue());
        if (b.getTimeWindow() != null) {
            dto.setStartAt(b.getTimeWindow().getStartAt());
            dto.setEndAt(b.getTimeWindow().getEndAt());
        }
        dto.setStatus(b.getStatus() == null ? null : b.getStatus().name());
        return dto;
    }

    public static AnnouncementDTO toAnnouncementDTO(Announcement a) {
        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setAnnouncementId(a.getId());
        dto.setTitle(a.getTitle());
        dto.setContent(a.getContent());
        dto.setCategory(a.getCategory());
        dto.setStatus(a.getStatus() == null ? null : a.getStatus().name());
        dto.setPinned(a.isPinned());
        dto.setPinOrder(a.getPinOrder());
        dto.setPublishedAt(a.getPublishedAt());
        dto.setReadCount(a.getReadCount());
        dto.setCoverUrl(a.getCoverUrl());
        return dto;
    }

    public static CampaignDTO toCampaignDTO(Campaign c) {
        CampaignDTO dto = new CampaignDTO();
        dto.setCampaignId(c.getId());
        dto.setCampaignCode(c.getCampaignCode());
        dto.setTitle(c.getTitle());
        dto.setDescription(c.getDescription());
        dto.setCampaignType(c.getCampaignType() == null ? null : c.getCampaignType().name());
        dto.setCoverUrl(c.getCoverUrl());
        if (c.getTimeWindow() != null) {
            dto.setStartAt(c.getTimeWindow().getStartAt());
            dto.setEndAt(c.getTimeWindow().getEndAt());
        }
        dto.setStatus(c.getStatus() == null ? null : c.getStatus().name());
        dto.setParticipantCount(c.getParticipantCount());
        dto.setRuleSummary(c.getRuleSummary());
        return dto;
    }

    public static CampaignSummaryDTO toCampaignSummaryDTO(Campaign c) {
        CampaignSummaryDTO dto = new CampaignSummaryDTO();
        dto.setCampaignId(c.getId());
        dto.setCampaignCode(c.getCampaignCode());
        dto.setTitle(c.getTitle());
        dto.setCampaignType(c.getCampaignType() == null ? null : c.getCampaignType().name());
        dto.setCoverUrl(c.getCoverUrl());
        dto.setStatus(c.getStatus() == null ? null : c.getStatus().name());
        if (c.getTimeWindow() != null) {
            dto.setStartAt(c.getTimeWindow().getStartAt());
            dto.setEndAt(c.getTimeWindow().getEndAt());
        }
        return dto;
    }

    public static RecommendationSlotDTO toRecommendSlotDTO(RecommendationSlot slot) {
        RecommendationSlotDTO dto = new RecommendationSlotDTO();
        dto.setSlotCode(slot.getSlotCode());
        dto.setSlotName(slot.getSlotName());
        dto.setStatus(slot.getStatus() == null ? null : slot.getStatus().name());
        dto.setDescription(slot.getDescription());
        if (slot.getItems() != null) {
            dto.setItems(slot.getItems().stream().map(OperationAssembler::toRecommendItemDTO).collect(Collectors.toList()));
        }
        return dto;
    }

    public static RecommendItemDTO toRecommendItemDTO(RecommendItem item) {
        RecommendItemDTO dto = new RecommendItemDTO();
        dto.setItemId(item.getId());
        if (item.getTargetRef() != null) {
            dto.setTargetType(item.getTargetRef().getTargetType());
            dto.setTargetId(item.getTargetRef().getTargetId());
        }
        dto.setTitle(item.getTitle());
        dto.setCoverUrl(item.getCoverUrl());
        dto.setSortOrder(item.getSortOrder());
        if (item.getTimeWindow() != null) {
            dto.setStartAt(item.getTimeWindow().getStartAt());
            dto.setEndAt(item.getTimeWindow().getEndAt());
        }
        dto.setStatus(item.getStatus());
        return dto;
    }

    public static HomeConfigurationDTO toHomeConfigDTO(HomeConfiguration config) {
        HomeConfigurationDTO dto = new HomeConfigurationDTO();
        dto.setConfigId(config.getId());
        dto.setChannel(config.getChannel());
        dto.setConfigName(config.getConfigName());
        dto.setStatus(config.getStatus() == null ? null : config.getStatus().name());
        dto.setTabConfigJson(config.getTabConfigJson());
        dto.setFeedConfigJson(config.getFeedConfigJson());
        dto.setDecorationJson(config.getDecorationJson());
        dto.setPublishedAt(config.getPublishedAt());
        if (config.getModules() != null) {
            dto.setModules(config.getModules().stream().map(m -> {
                HomeModuleDTO md = new HomeModuleDTO();
                md.setModuleCode(m.getModuleCode());
                md.setModuleType(m.getModuleType());
                md.setTitle(m.getTitle());
                md.setSortOrder(m.getSortOrder());
                md.setVisible(m.isVisible());
                md.setModuleJson(m.getModuleJson());
                return md;
            }).collect(Collectors.toList()));
        }
        return dto;
    }

    public static StartupPageDTO toStartupPageDTO(StartupPage page) {
        StartupPageDTO dto = new StartupPageDTO();
        dto.setStartupPageId(page.getId());
        dto.setPlatform(page.getPlatform());
        dto.setTitle(page.getTitle());
        dto.setMediaUrl(page.getMediaUrl());
        dto.setMediaType(page.getMediaType());
        dto.setDisplaySeconds(page.getDisplaySeconds());
        dto.setSkipSeconds(page.getSkipSeconds());
        if (page.getLinkTarget() != null) {
            dto.setLinkType(page.getLinkTarget().getLinkType());
            dto.setLinkValue(page.getLinkTarget().getLinkValue());
        }
        if (page.getTimeWindow() != null) {
            dto.setStartAt(page.getTimeWindow().getStartAt());
            dto.setEndAt(page.getTimeWindow().getEndAt());
        }
        dto.setStatus(page.getStatus());
        dto.setSortOrder(page.getSortOrder());
        return dto;
    }

    public static AppVersionCheckDTO toVersionCheckDTO(AppVersion latest, int currentCode) {
        AppVersionCheckDTO dto = new AppVersionCheckDTO();
        if (latest == null) {
            dto.setNeedUpdate(false);
            dto.setForceUpdate(false);
            return dto;
        }
        dto.setNeedUpdate(latest.needsUpdate(currentCode));
        dto.setForceUpdate(latest.isForceUpdate());
        dto.setLatestVersionName(latest.getVersionName());
        dto.setLatestVersionCode(latest.getVersionCode());
        dto.setDownloadUrl(latest.getDownloadUrl());
        dto.setReleaseNotes(latest.getReleaseNotes());
        return dto;
    }

    public static SensitiveMatchDTO match(List<SensitiveWord> words, String text) {
        SensitiveMatchDTO dto = new SensitiveMatchDTO();
        if (text == null || text.isBlank() || words == null) {
            dto.setMatched(false);
            dto.setHitWords(List.of());
            return dto;
        }
        String lower = text.toLowerCase();
        List<String> hits = words.stream()
                .filter(w -> lower.contains(w.getWordNormalized()))
                .map(SensitiveWord::getWord)
                .collect(Collectors.toList());
        dto.setHitWords(hits);
        dto.setMatched(!hits.isEmpty());
        dto.setMaxLevel(hits.isEmpty() ? null : words.stream()
                .filter(w -> lower.contains(w.getWordNormalized()))
                .map(SensitiveWord::getLevel).findFirst().orElse("WARN"));
        return dto;
    }
}
