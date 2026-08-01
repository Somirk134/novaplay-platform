package com.novaplay.module.companion.infrastructure.converter;

import com.novaplay.common.util.JsonUtils;
import com.novaplay.module.companion.domain.enums.*;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.model.vo.*;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.*;

import java.util.ArrayList;
import java.util.List;

public final class CompanionPersistenceConverter {

    private CompanionPersistenceConverter() {
    }

    public static Companion toCompanionDomain(CompanionCompanionDO d) {
        CompanionExtJson ext = d.getExtJson() == null ? null
                : JsonUtils.fromJson(d.getExtJson(), CompanionExtJson.class);
        return Companion.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .companionNo(CompanionNo.of(d.getCompanionNo()))
                .status(CompanionStatus.valueOf(d.getStatus()))
                .studioId(d.getStudioId())
                .intro(Intro.ofNullable(d.getIntro()))
                .voiceUrl(VoiceUrl.ofNullable(d.getVoiceUrl()))
                .voiceOssId(d.getVoiceOssId())
                .genderDisplay(d.getGenderDisplay())
                .companionLevel(d.getCompanionLevel())
                .recommended(Boolean.TRUE.equals(d.getIsRecommended()))
                .certifiedAt(d.getCertifiedAt())
                .bannedAt(d.getBannedAt())
                .bannedReason(d.getBannedReason())
                .extJson(ext)
                .build();
    }

    public static CompanionCompanionDO toCompanionDO(Companion c) {
        CompanionCompanionDO d = new CompanionCompanionDO();
        d.setUserId(c.getUserId());
        d.setCompanionNo(c.getCompanionNo().value());
        d.setStatus(c.getStatus().name());
        d.setStudioId(c.getStudioId());
        d.setIntro(c.getIntro() == null ? null : c.getIntro().value());
        d.setVoiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value());
        d.setVoiceOssId(c.getVoiceOssId());
        d.setGenderDisplay(c.getGenderDisplay());
        d.setCompanionLevel(c.getCompanionLevel());
        d.setIsRecommended(c.isRecommended());
        d.setCertifiedAt(c.getCertifiedAt());
        d.setBannedAt(c.getBannedAt());
        d.setBannedReason(c.getBannedReason());
        d.setExtJson(c.getExtJson() == null ? null : JsonUtils.toJson(c.getExtJson()));
        return d;
    }

    public static CompanionApply toApplyDomain(CompanionApplyDO d, List<VerifyMaterial> materials) {
        return CompanionApply.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .companionId(d.getCompanionId())
                .applyNo(d.getApplyNo())
                .applyReason(d.getApplyReason())
                .realNameVerified(Boolean.TRUE.equals(d.getRealNameVerified()))
                .status(ApplyStatus.valueOf(d.getStatus()))
                .auditTaskId(d.getAuditTaskId())
                .rejectReason(d.getRejectReason())
                .approvedAt(d.getApprovedAt())
                .rejectedAt(d.getRejectedAt())
                .materials(materials)
                .build();
    }

    public static CompanionApplyDO toApplyDO(CompanionApply a) {
        CompanionApplyDO d = new CompanionApplyDO();
        d.setUserId(a.getUserId());
        d.setCompanionId(a.getCompanionId());
        d.setApplyNo(a.getApplyNo());
        d.setApplyReason(a.getApplyReason());
        d.setRealNameVerified(a.isRealNameVerified());
        d.setStatus(a.getStatus().name());
        d.setAuditTaskId(a.getAuditTaskId());
        d.setRejectReason(a.getRejectReason());
        d.setApprovedAt(a.getApprovedAt());
        d.setRejectedAt(a.getRejectedAt());
        return d;
    }

    public static VerifyMaterial toMaterialDomain(CompanionVerifyMaterialDO d) {
        return VerifyMaterial.builder()
                .id(d.getId())
                .bizType(MaterialBizType.valueOf(d.getBizType()))
                .bizId(d.getBizId())
                .materialType(MaterialType.valueOf(d.getMaterialType()))
                .ossFileId(d.getOssFileId())
                .fileUrl(d.getFileUrl())
                .fileName(d.getFileName())
                .fileSize(d.getFileSize())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .auditStatus(MaterialAuditStatus.valueOf(d.getAuditStatus()))
                .build();
    }

    public static CompanionVerifyMaterialDO toMaterialDO(VerifyMaterial m) {
        CompanionVerifyMaterialDO d = new CompanionVerifyMaterialDO();
        d.setBizType(m.getBizType().name());
        d.setBizId(m.getBizId());
        d.setMaterialType(m.getMaterialType().name());
        d.setOssFileId(m.getOssFileId());
        d.setFileUrl(m.getFileUrl());
        d.setFileName(m.getFileName());
        d.setFileSize(m.getFileSize());
        d.setSortOrder(m.getSortOrder());
        d.setAuditStatus(m.getAuditStatus().name());
        return d;
    }

    public static OnlineStatus toOnlineDomain(CompanionOnlineStatusDO d) {
        return OnlineStatus.builder()
                .id(d.getId())
                .companionId(d.getCompanionId())
                .status(OnlineStatusType.valueOf(d.getStatus()))
                .busyReason(d.getBusyReason())
                .lastHeartbeatAt(d.getLastHeartbeatAt())
                .lastOnlineAt(d.getLastOnlineAt())
                .lastOfflineAt(d.getLastOfflineAt())
                .deviceType(d.getDeviceType())
                .clientIp(d.getClientIp())
                .build();
    }

    public static CompanionOnlineStatusDO toOnlineDO(OnlineStatus s) {
        CompanionOnlineStatusDO d = new CompanionOnlineStatusDO();
        d.setCompanionId(s.getCompanionId());
        d.setStatus(s.getStatus().name());
        d.setBusyReason(s.getBusyReason());
        d.setLastHeartbeatAt(s.getLastHeartbeatAt());
        d.setLastOnlineAt(s.getLastOnlineAt());
        d.setLastOfflineAt(s.getLastOfflineAt());
        d.setDeviceType(s.getDeviceType());
        d.setClientIp(s.getClientIp());
        return d;
    }

    public static AcceptStatus toAcceptDomain(CompanionAcceptStatusDO d) {
        return AcceptStatus.builder()
                .id(d.getId())
                .companionId(d.getCompanionId())
                .acceptMode(AcceptMode.valueOf(d.getAcceptMode()))
                .acceptStatus(AcceptStatusType.valueOf(d.getAcceptStatus()))
                .maxConcurrentOrders(d.getMaxConcurrentOrders())
                .autoAcceptGameIds(d.getAutoAcceptGameIds())
                .autoAcceptTimeRange(d.getAutoAcceptTimeRange())
                .restUntil(d.getRestUntil())
                .lastAcceptAt(d.getLastAcceptAt())
                .todayAcceptCount(d.getTodayAcceptCount() == null ? 0 : d.getTodayAcceptCount())
                .build();
    }

    public static CompanionAcceptStatusDO toAcceptDO(AcceptStatus s) {
        CompanionAcceptStatusDO d = new CompanionAcceptStatusDO();
        d.setCompanionId(s.getCompanionId());
        d.setAcceptMode(s.getAcceptMode().name());
        d.setAcceptStatus(s.getAcceptStatus().name());
        d.setMaxConcurrentOrders(s.getMaxConcurrentOrders());
        d.setAutoAcceptGameIds(s.getAutoAcceptGameIds());
        d.setAutoAcceptTimeRange(s.getAutoAcceptTimeRange());
        d.setRestUntil(s.getRestUntil());
        d.setLastAcceptAt(s.getLastAcceptAt());
        d.setTodayAcceptCount(s.getTodayAcceptCount());
        return d;
    }

    public static CompanionGame toGameDomain(CompanionGameDO d, List<GameArea> areas,
                                               List<GameRank> ranks, List<GameHero> heroes,
                                               List<GamePosition> positions, CompanionSkill skill) {
        return CompanionGame.builder()
                .id(d.getId())
                .companionId(d.getCompanionId())
                .gameId(d.getGameId())
                .gameCode(d.getGameCode())
                .gameName(d.getGameName())
                .status(GameBindStatus.valueOf(d.getStatus()))
                .primary(Boolean.TRUE.equals(d.getIsPrimary()))
                .certifiedAt(d.getCertifiedAt())
                .expireAt(d.getExpireAt())
                .serviceCount(d.getServiceCount() == null ? 0 : d.getServiceCount())
                .areas(new ArrayList<>(areas))
                .ranks(new ArrayList<>(ranks))
                .heroes(new ArrayList<>(heroes))
                .positions(new ArrayList<>(positions))
                .skill(skill)
                .build();
    }

    public static CompanionGameDO toGameDO(CompanionGame g) {
        CompanionGameDO d = new CompanionGameDO();
        d.setCompanionId(g.getCompanionId());
        d.setGameId(g.getGameId());
        d.setGameCode(g.getGameCode());
        d.setGameName(g.getGameName());
        d.setStatus(g.getStatus().name());
        d.setIsPrimary(g.isPrimary());
        d.setCertifiedAt(g.getCertifiedAt());
        d.setExpireAt(g.getExpireAt());
        d.setServiceCount(g.getServiceCount());
        return d;
    }

    public static GameArea toAreaDomain(CompanionGameAreaDO d) {
        return GameArea.builder()
                .id(d.getId())
                .companionGameId(d.getCompanionGameId())
                .companionId(d.getCompanionId())
                .gameId(d.getGameId())
                .gameAreaId(d.getGameAreaId())
                .areaCode(d.getAreaCode())
                .areaName(d.getAreaName())
                .status(d.getStatus())
                .build();
    }

    public static CompanionGameAreaDO toAreaDO(GameArea a) {
        CompanionGameAreaDO d = new CompanionGameAreaDO();
        d.setCompanionGameId(a.getCompanionGameId());
        d.setCompanionId(a.getCompanionId());
        d.setGameId(a.getGameId());
        d.setGameAreaId(a.getGameAreaId());
        d.setAreaCode(a.getAreaCode());
        d.setAreaName(a.getAreaName());
        d.setStatus(a.getStatus());
        return d;
    }

    public static GameRank toRankDomain(CompanionRankDO d) {
        return GameRank.builder()
                .id(d.getId())
                .companionGameId(d.getCompanionGameId())
                .companionId(d.getCompanionId())
                .gameId(d.getGameId())
                .gameRankId(d.getGameRankId())
                .rankName(d.getRankName())
                .rankLevel(d.getRankLevel())
                .rankScore(d.getRankScore() == null ? 0 : d.getRankScore())
                .rankIconUrl(d.getRankIconUrl())
                .current(Boolean.TRUE.equals(d.getIsCurrent()))
                .verifiedAt(d.getVerifiedAt())
                .build();
    }

    public static CompanionRankDO toRankDO(GameRank r) {
        CompanionRankDO d = new CompanionRankDO();
        d.setCompanionGameId(r.getCompanionGameId());
        d.setCompanionId(r.getCompanionId());
        d.setGameId(r.getGameId());
        d.setGameRankId(r.getGameRankId());
        d.setRankName(r.getRankName());
        d.setRankLevel(r.getRankLevel());
        d.setRankScore(r.getRankScore());
        d.setRankIconUrl(r.getRankIconUrl());
        d.setIsCurrent(r.isCurrent());
        d.setVerifiedAt(r.getVerifiedAt());
        return d;
    }

    public static GameHero toHeroDomain(CompanionHeroDO d) {
        return GameHero.builder()
                .id(d.getId())
                .companionGameId(d.getCompanionGameId())
                .companionId(d.getCompanionId())
                .gameId(d.getGameId())
                .gameHeroId(d.getGameHeroId())
                .heroName(d.getHeroName())
                .heroIconUrl(d.getHeroIconUrl())
                .proficiency(d.getProficiency() == null ? 0 : d.getProficiency())
                .primary(Boolean.TRUE.equals(d.getIsPrimary()))
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .build();
    }

    public static CompanionHeroDO toHeroDO(GameHero h) {
        CompanionHeroDO d = new CompanionHeroDO();
        d.setCompanionGameId(h.getCompanionGameId());
        d.setCompanionId(h.getCompanionId());
        d.setGameId(h.getGameId());
        d.setGameHeroId(h.getGameHeroId());
        d.setHeroName(h.getHeroName());
        d.setHeroIconUrl(h.getHeroIconUrl());
        d.setProficiency(h.getProficiency());
        d.setIsPrimary(h.isPrimary());
        d.setSortOrder(h.getSortOrder());
        return d;
    }

    public static GamePosition toPositionDomain(CompanionPositionDO d) {
        return GamePosition.builder()
                .id(d.getId())
                .companionGameId(d.getCompanionGameId())
                .companionId(d.getCompanionId())
                .gameId(d.getGameId())
                .gamePositionId(d.getGamePositionId())
                .positionCode(d.getPositionCode())
                .positionName(d.getPositionName())
                .primary(Boolean.TRUE.equals(d.getIsPrimary()))
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .build();
    }

    public static CompanionPositionDO toPositionDO(GamePosition p) {
        CompanionPositionDO d = new CompanionPositionDO();
        d.setCompanionGameId(p.getCompanionGameId());
        d.setCompanionId(p.getCompanionId());
        d.setGameId(p.getGameId());
        d.setGamePositionId(p.getGamePositionId());
        d.setPositionCode(p.getPositionCode());
        d.setPositionName(p.getPositionName());
        d.setIsPrimary(p.isPrimary());
        d.setSortOrder(p.getSortOrder());
        return d;
    }

    public static CompanionSkill toSkillDomain(CompanionSkillDO d) {
        return CompanionSkill.builder()
                .id(d.getId())
                .companionGameId(d.getCompanionGameId())
                .companionId(d.getCompanionId())
                .gameId(d.getGameId())
                .winRate(d.getWinRate())
                .totalGames(d.getTotalGames())
                .mvpCount(d.getMvpCount())
                .specialtyDesc(d.getSpecialtyDesc())
                .status(SkillStatus.valueOf(d.getStatus()))
                .auditTaskId(d.getAuditTaskId())
                .rejectReason(d.getRejectReason())
                .approvedAt(d.getApprovedAt())
                .expireAt(d.getExpireAt())
                .build();
    }

    public static CompanionSkillDO toSkillDO(CompanionSkill s) {
        CompanionSkillDO d = new CompanionSkillDO();
        d.setCompanionGameId(s.getCompanionGameId());
        d.setCompanionId(s.getCompanionId());
        d.setGameId(s.getGameId());
        d.setWinRate(s.getWinRate());
        d.setTotalGames(s.getTotalGames());
        d.setMvpCount(s.getMvpCount());
        d.setSpecialtyDesc(s.getSpecialtyDesc());
        d.setStatus(s.getStatus().name());
        d.setAuditTaskId(s.getAuditTaskId());
        d.setRejectReason(s.getRejectReason());
        d.setApprovedAt(s.getApprovedAt());
        d.setExpireAt(s.getExpireAt());
        return d;
    }

    public static CompanionService toServiceDomain(CompanionServiceDO d, List<ServicePrice> prices) {
        return CompanionService.builder()
                .id(d.getId())
                .companionId(d.getCompanionId())
                .companionGameId(d.getCompanionGameId())
                .gameId(d.getGameId())
                .serviceNo(d.getServiceNo())
                .serviceTitle(d.getServiceTitle())
                .serviceDesc(d.getServiceDesc())
                .coverUrl(d.getCoverUrl())
                .status(ServiceStatus.valueOf(d.getStatus()))
                .auditTaskId(d.getAuditTaskId())
                .rejectReason(d.getRejectReason())
                .onShelfAt(d.getOnShelfAt())
                .offShelfAt(d.getOffShelfAt())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .prices(new ArrayList<>(prices))
                .build();
    }

    public static CompanionServiceDO toServiceDO(CompanionService s) {
        CompanionServiceDO d = new CompanionServiceDO();
        d.setCompanionId(s.getCompanionId());
        d.setCompanionGameId(s.getCompanionGameId());
        d.setGameId(s.getGameId());
        d.setServiceNo(s.getServiceNo());
        d.setServiceTitle(s.getServiceTitle());
        d.setServiceDesc(s.getServiceDesc());
        d.setCoverUrl(s.getCoverUrl());
        d.setStatus(s.getStatus().name());
        d.setAuditTaskId(s.getAuditTaskId());
        d.setRejectReason(s.getRejectReason());
        d.setOnShelfAt(s.getOnShelfAt());
        d.setOffShelfAt(s.getOffShelfAt());
        d.setSortOrder(s.getSortOrder());
        return d;
    }

    public static ServicePrice toPriceDomain(CompanionPriceDO d) {
        return ServicePrice.builder()
                .id(d.getId())
                .serviceId(d.getServiceId())
                .companionId(d.getCompanionId())
                .pricingType(PricingType.valueOf(d.getPricingType()))
                .pricingLabel(d.getPricingLabel())
                .unitPrice(d.getUnitPrice() == null ? 0L : d.getUnitPrice())
                .packagePrice(d.getPackagePrice())
                .minQuantity(d.getMinQuantity() == null ? 1 : d.getMinQuantity())
                .maxQuantity(d.getMaxQuantity())
                .periodMinutes(d.getPeriodMinutes())
                .defaultPrice(Boolean.TRUE.equals(d.getIsDefault()))
                .status(PriceStatus.valueOf(d.getStatus()))
                .build();
    }

    public static CompanionPriceDO toPriceDO(ServicePrice p) {
        CompanionPriceDO d = new CompanionPriceDO();
        d.setServiceId(p.getServiceId());
        d.setCompanionId(p.getCompanionId());
        d.setPricingType(p.getPricingType().name());
        d.setPricingLabel(p.getPricingLabel());
        d.setUnitPrice(p.getUnitPrice());
        d.setPackagePrice(p.getPackagePrice());
        d.setMinQuantity(p.getMinQuantity());
        d.setMaxQuantity(p.getMaxQuantity());
        d.setPeriodMinutes(p.getPeriodMinutes());
        d.setIsDefault(p.isDefaultPrice());
        d.setStatus(p.getStatus().name());
        return d;
    }

    public static CompanionSchedule toScheduleDomain(CompanionScheduleDO d, List<ScheduleDetail> details) {
        return CompanionSchedule.builder()
                .id(d.getId())
                .companionId(d.getCompanionId())
                .scheduleName(d.getScheduleName())
                .scheduleType(ScheduleType.valueOf(d.getScheduleType()))
                .effectiveFrom(d.getEffectiveFrom())
                .effectiveTo(d.getEffectiveTo())
                .timezone(d.getTimezone())
                .status(ScheduleStatus.valueOf(d.getStatus()))
                .details(new ArrayList<>(details))
                .build();
    }

    public static CompanionScheduleDO toScheduleDO(CompanionSchedule s) {
        CompanionScheduleDO d = new CompanionScheduleDO();
        d.setCompanionId(s.getCompanionId());
        d.setScheduleName(s.getScheduleName());
        d.setScheduleType(s.getScheduleType().name());
        d.setEffectiveFrom(s.getEffectiveFrom());
        d.setEffectiveTo(s.getEffectiveTo());
        d.setTimezone(s.getTimezone());
        d.setStatus(s.getStatus().name());
        return d;
    }

    public static ScheduleDetail toScheduleDetailDomain(CompanionScheduleDetailDO d) {
        return ScheduleDetail.builder()
                .id(d.getId())
                .scheduleId(d.getScheduleId())
                .companionId(d.getCompanionId())
                .dayOfWeek(d.getDayOfWeek())
                .startTime(d.getStartTime())
                .endTime(d.getEndTime())
                .available(Boolean.TRUE.equals(d.getIsAvailable()))
                .build();
    }

    public static CompanionScheduleDetailDO toScheduleDetailDO(ScheduleDetail detail) {
        CompanionScheduleDetailDO d = new CompanionScheduleDetailDO();
        d.setScheduleId(detail.getScheduleId());
        d.setCompanionId(detail.getCompanionId());
        d.setDayOfWeek(detail.getDayOfWeek());
        d.setStartTime(detail.getStartTime());
        d.setEndTime(detail.getEndTime());
        d.setIsAvailable(detail.isAvailable());
        return d;
    }

    public static CompanionTag toTagDomain(CompanionTagDO d) {
        return CompanionTag.builder()
                .id(d.getId())
                .tagCode(d.getTagCode())
                .tagName(d.getTagName())
                .tagType(TagType.valueOf(d.getTagType()))
                .tagGroup(d.getTagGroup())
                .iconUrl(d.getIconUrl())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .status(TagStatus.valueOf(d.getStatus()))
                .build();
    }

    public static CompanionTagDO toTagDO(CompanionTag t) {
        CompanionTagDO d = new CompanionTagDO();
        d.setTagCode(t.getTagCode());
        d.setTagName(t.getTagName());
        d.setTagType(t.getTagType().name());
        d.setTagGroup(t.getTagGroup());
        d.setIconUrl(t.getIconUrl());
        d.setSortOrder(t.getSortOrder());
        d.setStatus(t.getStatus().name());
        return d;
    }

    public static TagRelation toTagRelationDomain(CompanionTagRelationDO d) {
        return TagRelation.builder()
                .id(d.getId())
                .targetType(TagTargetType.valueOf(d.getTargetType()))
                .targetId(d.getTargetId())
                .tagId(d.getTagId())
                .companionId(d.getCompanionId())
                .source(d.getSource())
                .build();
    }

    public static CompanionTagRelationDO toTagRelationDO(TagRelation r) {
        CompanionTagRelationDO d = new CompanionTagRelationDO();
        d.setTargetType(r.getTargetType().name());
        d.setTargetId(r.getTargetId());
        d.setTagId(r.getTagId());
        d.setCompanionId(r.getCompanionId());
        d.setSource(r.getSource());
        return d;
    }
}
