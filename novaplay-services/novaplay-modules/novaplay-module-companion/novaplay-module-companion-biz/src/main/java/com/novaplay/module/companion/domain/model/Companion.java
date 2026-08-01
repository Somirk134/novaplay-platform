package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.vo.AvatarUrl;
import com.novaplay.module.companion.domain.model.vo.CompanionExtJson;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.model.vo.CoverUrl;
import com.novaplay.module.companion.domain.model.vo.Intro;
import com.novaplay.module.companion.domain.model.vo.VoiceUrl;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Companion {

    private Long id;
    private Long userId;
    private CompanionNo companionNo;
    private CompanionStatus status;
    private Long studioId;
    private Intro intro;
    private VoiceUrl voiceUrl;
    private Long voiceOssId;
    private Integer genderDisplay;
    private Integer companionLevel;
    private boolean recommended;
    private LocalDateTime certifiedAt;
    private LocalDateTime bannedAt;
    private String bannedReason;
    private CompanionExtJson extJson;

    public void updateIntro(Intro intro) {
        assertCertifiedOrPending();
        this.intro = intro;
    }

    public void updateVoice(VoiceUrl voiceUrl, Long voiceOssId) {
        assertCertifiedOrPending();
        this.voiceUrl = voiceUrl;
        this.voiceOssId = voiceOssId;
    }

    public void updateAvatar(AvatarUrl avatarUrl) {
        assertCertifiedOrPending();
        if (extJson == null) {
            extJson = new CompanionExtJson();
        }
        extJson.setAvatarUrl(avatarUrl == null ? null : avatarUrl.value());
    }

    public void updateCover(CoverUrl coverUrl) {
        assertCertifiedOrPending();
        if (extJson == null) {
            extJson = new CompanionExtJson();
        }
        extJson.setCoverUrl(coverUrl == null ? null : coverUrl.value());
    }

    public void approve(LocalDateTime at) {
        if (status != CompanionStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.CERTIFIED;
        this.certifiedAt = at;
    }

    public void reject() {
        if (status != CompanionStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
    }

    public void ban(String reason, LocalDateTime at) {
        if (status == CompanionStatus.DEACTIVATED) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.BANNED;
        this.bannedReason = reason;
        this.bannedAt = at;
    }

    public void restore() {
        if (status != CompanionStatus.BANNED) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.CERTIFIED;
        this.bannedReason = null;
        this.bannedAt = null;
    }

    public void quit() {
        if (status == CompanionStatus.DEACTIVATED) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.DEACTIVATED;
    }

    public void reapply() {
        if (status != CompanionStatus.DEACTIVATED && status != CompanionStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.PENDING;
        this.certifiedAt = null;
    }

    public boolean isCertified() {
        return status == CompanionStatus.CERTIFIED;
    }

    public AvatarUrl avatarUrl() {
        return extJson == null ? null : AvatarUrl.ofNullable(extJson.getAvatarUrl());
    }

    public CoverUrl coverUrl() {
        return extJson == null ? null : CoverUrl.ofNullable(extJson.getCoverUrl());
    }

    private void assertCertifiedOrPending() {
        if (status != CompanionStatus.CERTIFIED && status != CompanionStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
    }
}
