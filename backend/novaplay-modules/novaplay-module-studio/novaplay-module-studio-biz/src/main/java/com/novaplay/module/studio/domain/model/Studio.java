package com.novaplay.module.studio.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import com.novaplay.module.studio.domain.enums.StudioStatus;
import com.novaplay.module.studio.domain.model.vo.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Studio {

    private Long id;
    private Long ownerId;
    private StudioNo studioNo;
    private StudioName studioName;
    private LogoUrl logoUrl;
    private Intro intro;
    private StudioStatus status;
    private Integer level;
    private Integer memberCount;
    private Long totalIncome;
    private BigDecimal avgRating;
    private Long auditTaskId;
    private StudioExtRemark extRemark;
    private LocalDateTime createdAt;

    public void updateProfile(StudioName studioName, Intro intro) {
        assertEditable();
        if (studioName != null) {
            this.studioName = studioName;
        }
        if (intro != null) {
            this.intro = intro;
        }
    }

    public void updateLogo(LogoUrl logoUrl) {
        assertEditable();
        this.logoUrl = logoUrl;
    }

    public void updateCover(CoverUrl coverUrl) {
        assertEditable();
        ensureExtRemark();
        extRemark.setCoverUrl(coverUrl == null ? null : coverUrl.value());
    }

    public void updateNotice(Notice notice) {
        assertEditable();
        ensureExtRemark();
        extRemark.setNotice(notice == null ? null : notice.value());
    }

    public void updateIntro(Intro intro) {
        assertEditable();
        this.intro = intro;
    }

    public void approve(LocalDateTime at) {
        if (status != StudioStatus.PENDING) {
            throw new BusinessException(StudioErrorCode.INVALID_STUDIO_STATUS);
        }
        this.status = StudioStatus.ACTIVE;
    }

    public void enable() {
        if (status != StudioStatus.SUSPENDED) {
            throw new BusinessException(StudioErrorCode.INVALID_STUDIO_STATUS);
        }
        this.status = StudioStatus.ACTIVE;
        if (extRemark != null) {
            extRemark.setBanReason(null);
        }
    }

    public void disable() {
        if (status != StudioStatus.ACTIVE) {
            throw new BusinessException(StudioErrorCode.INVALID_STUDIO_STATUS);
        }
        this.status = StudioStatus.SUSPENDED;
    }

    public void ban(String reason) {
        if (status != StudioStatus.ACTIVE) {
            throw new BusinessException(StudioErrorCode.INVALID_STUDIO_STATUS);
        }
        this.status = StudioStatus.SUSPENDED;
        ensureExtRemark();
        extRemark.setBanReason(reason);
    }

    public void restore() {
        if (status != StudioStatus.SUSPENDED) {
            throw new BusinessException(StudioErrorCode.INVALID_STUDIO_STATUS);
        }
        this.status = StudioStatus.ACTIVE;
        if (extRemark != null) {
            extRemark.setBanReason(null);
        }
    }

    public void dissolve() {
        if (status == StudioStatus.DISSOLVED) {
            throw new BusinessException(StudioErrorCode.INVALID_STUDIO_STATUS);
        }
        this.status = StudioStatus.DISSOLVED;
    }

    public void incrementMemberCount() {
        this.memberCount = memberCount == null ? 1 : memberCount + 1;
    }

    public void decrementMemberCount() {
        if (memberCount != null && memberCount > 0) {
            this.memberCount = memberCount - 1;
        }
    }

    public void recordIncome(long income) {
        this.totalIncome = (totalIncome == null ? 0L : totalIncome) + income;
    }

    public void changeOwner(Long newOwnerId) {
        this.ownerId = newOwnerId;
    }

    public boolean isActive() {
        return status == StudioStatus.ACTIVE;
    }

    public CoverUrl coverUrl() {
        return extRemark == null ? null : CoverUrl.ofNullable(extRemark.getCoverUrl());
    }

    public Notice notice() {
        return extRemark == null ? null : Notice.ofNullable(extRemark.getNotice());
    }

    public String dispatchMode() {
        return extRemark == null ? null : extRemark.getDispatchMode();
    }

    private void assertEditable() {
        if (status != StudioStatus.PENDING && status != StudioStatus.ACTIVE) {
            throw new BusinessException(StudioErrorCode.INVALID_STUDIO_STATUS);
        }
    }

    private void ensureExtRemark() {
        if (extRemark == null) {
            extRemark = new StudioExtRemark();
        }
    }
}
