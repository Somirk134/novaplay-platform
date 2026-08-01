package com.novaplay.module.studio.infrastructure.converter;

import com.novaplay.common.util.JsonUtils;
import com.novaplay.module.studio.domain.enums.ApplyStatus;
import com.novaplay.module.studio.domain.enums.MemberRole;
import com.novaplay.module.studio.domain.enums.MemberStatus;
import com.novaplay.module.studio.domain.enums.StudioStatus;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.model.StudioApply;
import com.novaplay.module.studio.domain.model.StudioMember;
import com.novaplay.module.studio.domain.model.vo.*;
import com.novaplay.module.studio.infrastructure.persistence.dataobject.StudioApplyDO;
import com.novaplay.module.studio.infrastructure.persistence.dataobject.StudioMemberDO;
import com.novaplay.module.studio.infrastructure.persistence.dataobject.StudioStudioDO;

public final class StudioPersistenceConverter {

    private StudioPersistenceConverter() {
    }

    public static Studio toStudioDomain(StudioStudioDO d) {
        StudioExtRemark ext = d.getRemark() == null ? null
                : JsonUtils.fromJson(d.getRemark(), StudioExtRemark.class);
        return Studio.builder()
                .id(d.getId())
                .ownerId(d.getOwnerId())
                .studioNo(StudioNo.of(d.getStudioNo()))
                .studioName(StudioName.ofNullable(d.getStudioName()))
                .logoUrl(LogoUrl.ofNullable(d.getLogoUrl()))
                .intro(Intro.ofNullable(d.getIntro()))
                .status(StudioStatus.valueOf(d.getStatus()))
                .level(d.getLevel())
                .memberCount(d.getMemberCount())
                .totalIncome(d.getTotalIncome())
                .avgRating(d.getAvgRating())
                .auditTaskId(d.getAuditTaskId())
                .extRemark(ext)
                .createdAt(d.getCreateTime())
                .build();
    }

    public static StudioStudioDO toStudioDO(Studio s) {
        StudioStudioDO d = new StudioStudioDO();
        d.setOwnerId(s.getOwnerId());
        d.setStudioNo(s.getStudioNo().value());
        d.setStudioName(s.getStudioName() == null ? null : s.getStudioName().value());
        d.setLogoUrl(s.getLogoUrl() == null ? null : s.getLogoUrl().value());
        d.setIntro(s.getIntro() == null ? null : s.getIntro().value());
        d.setStatus(s.getStatus().name());
        d.setLevel(s.getLevel());
        d.setMemberCount(s.getMemberCount());
        d.setTotalIncome(s.getTotalIncome());
        d.setAvgRating(s.getAvgRating());
        d.setAuditTaskId(s.getAuditTaskId());
        d.setRemark(s.getExtRemark() == null ? null : JsonUtils.toJson(s.getExtRemark()));
        return d;
    }

    public static StudioApply toApplyDomain(StudioApplyDO d) {
        return StudioApply.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .studioId(d.getStudioId())
                .applyNo(d.getApplyNo())
                .studioName(d.getRemark())
                .applyReason(d.getApplyReason())
                .status(ApplyStatus.valueOf(d.getStatus()))
                .auditTaskId(d.getAuditTaskId())
                .rejectReason(d.getRejectReason())
                .approvedAt(d.getApprovedAt())
                .rejectedAt(d.getRejectedAt())
                .build();
    }

    public static StudioApplyDO toApplyDO(StudioApply a) {
        StudioApplyDO d = new StudioApplyDO();
        d.setUserId(a.getUserId());
        d.setStudioId(a.getStudioId());
        d.setApplyNo(a.getApplyNo());
        d.setApplyReason(a.getApplyReason());
        d.setStatus(a.getStatus().name());
        d.setAuditTaskId(a.getAuditTaskId());
        d.setRejectReason(a.getRejectReason());
        d.setApprovedAt(a.getApprovedAt());
        d.setRejectedAt(a.getRejectedAt());
        d.setRemark(a.getStudioName());
        return d;
    }

    public static StudioMember toMemberDomain(StudioMemberDO d) {
        MemberExtRemark ext = d.getRemark() == null ? null
                : JsonUtils.fromJson(d.getRemark(), MemberExtRemark.class);
        return StudioMember.builder()
                .id(d.getId())
                .studioId(d.getStudioId())
                .companionId(d.getCompanionId())
                .userId(d.getUserId())
                .role(MemberRole.valueOf(d.getRole()))
                .shareRatio(d.getShareRatio())
                .status(MemberStatus.valueOf(d.getStatus()))
                .joinedAt(d.getJoinedAt())
                .extRemark(ext)
                .build();
    }

    public static StudioMemberDO toMemberDO(StudioMember m) {
        StudioMemberDO d = new StudioMemberDO();
        d.setStudioId(m.getStudioId());
        d.setCompanionId(m.getCompanionId());
        d.setUserId(m.getUserId());
        d.setRole(m.getRole().name());
        d.setShareRatio(m.getShareRatio());
        d.setStatus(m.getStatus().name());
        d.setJoinedAt(m.getJoinedAt());
        d.setRemark(m.getExtRemark() == null ? null : JsonUtils.toJson(m.getExtRemark()));
        return d;
    }
}
