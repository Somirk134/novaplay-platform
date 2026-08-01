package com.novaplay.module.user.application.assembler;

import com.novaplay.module.user.api.dto.UserDTO;
import com.novaplay.module.user.application.command.UpdatePrivacyCommand;
import com.novaplay.module.user.application.dto.DeactivateApplyDTO;
import com.novaplay.module.user.application.dto.FavoriteDTO;
import com.novaplay.module.user.application.dto.GrowthInfoDTO;
import com.novaplay.module.user.application.dto.PreferenceDTO;
import com.novaplay.module.user.application.dto.RealNameApplyDTO;
import com.novaplay.module.user.application.dto.SecuritySettingDTO;
import com.novaplay.module.user.application.dto.UserProfileDTO;
import com.novaplay.module.user.application.vo.SecuritySettingVO;
import com.novaplay.module.user.application.vo.UserBriefVO;
import com.novaplay.module.user.domain.model.DeactivateApply;
import com.novaplay.module.user.domain.model.Favorite;
import com.novaplay.module.user.domain.model.RealNameApply;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.model.UserProfile;
import com.novaplay.module.user.domain.model.UserSecuritySetting;
import com.novaplay.module.user.domain.model.vo.PrivacySettings;
import com.novaplay.module.user.domain.service.GrowthPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Domain model → DTO/VO assembler for the user application layer.
 */
@Component
@RequiredArgsConstructor
public class UserAssembler {

    private final PrivacySettingsConverter privacySettingsConverter;

    public UserProfileDTO toProfileDTO(User user, UserProfile profile) {
        return UserProfileDTO.builder()
                .userId(user.getId())
                .userNo(user.getUserNo())
                .nickname(user.getNickname().value())
                .avatarUrl(profile.getAvatarUrl())
                .gender(profile.getGender().getCode())
                .birthday(profile.getBirthday())
                .province(profile.getRegion().province())
                .city(profile.getRegion().city())
                .signature(profile.getSignature())
                .language(profile.getLanguage())
                .timezone(profile.getTimezone())
                .status(user.getStatus().name())
                .realNamed(user.isRealNamed())
                .companion(user.isCompanion())
                .member(user.isMember())
                .userLevel(user.getUserLevel())
                .growthValue(user.getGrowthValue())
                .creditScore(user.getCreditScore().value())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public RealNameApplyDTO toRealNameApplyDTO(RealNameApply apply) {
        return RealNameApplyDTO.builder()
                .applyId(apply.getId())
                .status(apply.getStatus().name())
                .maskedRealName(apply.getRealName().masked())
                .maskedIdCardNo(apply.getIdCard().masked())
                .rejectReason(apply.getRejectReason())
                .approvedAt(apply.getApprovedAt())
                .build();
    }

    public PreferenceDTO toPreferenceDTO(UserPreference preference) {
        return PreferenceDTO.builder()
                .notifyOrder(preference.isNotifyOrder())
                .notifyActivity(preference.isNotifyActivity())
                .notifySocial(preference.isNotifySocial())
                .dndStartTime(preference.getDndStartTime())
                .dndEndTime(preference.getDndEndTime())
                .privacy(privacySettingsConverter.toTarget(preference.getPrivacy()))
                .build();
    }

    public SecuritySettingDTO toSecuritySettingDTO(UserSecuritySetting setting) {
        return SecuritySettingDTO.builder()
                .payPasswordSet(setting.isPayPasswordSet())
                .withdrawPasswordSet(setting.isWithdrawPasswordSet())
                .build();
    }

    public SecuritySettingVO toSecuritySettingVO(UserSecuritySetting setting) {
        return SecuritySettingVO.builder()
                .payPasswordSet(setting.isPayPasswordSet())
                .withdrawPasswordSet(setting.isWithdrawPasswordSet())
                .build();
    }

    public DeactivateApplyDTO toDeactivateApplyDTO(DeactivateApply apply) {
        return DeactivateApplyDTO.builder()
                .applyId(apply.getId())
                .status(apply.getStatus().name())
                .reason(apply.getReason())
                .coolingEndAt(apply.getCoolingEndAt())
                .completedAt(apply.getCompletedAt())
                .build();
    }

    public GrowthInfoDTO toGrowthInfoDTO(User user, GrowthPolicy policy) {
        int growth = user.getGrowthValue();
        int level = user.getUserLevel();
        boolean maxed = level >= GrowthPolicy.MAX_LEVEL;
        return GrowthInfoDTO.builder()
                .userLevel(level)
                .growthValue(growth)
                .maxLevel(GrowthPolicy.MAX_LEVEL)
                .growthToNextLevel(policy.growthToNextLevel(growth))
                .nextLevelThreshold(maxed ? null : policy.thresholdOf(level + 1))
                .build();
    }

    public FavoriteDTO toFavoriteDTO(Favorite favorite) {
        return FavoriteDTO.builder()
                .companionId(favorite.getCompanionId())
                .favoritedAt(favorite.getCreatedAt())
                .build();
    }

    public UserBriefVO toBriefVO(User user, UserProfile profile, boolean online, Boolean mutual) {
        return UserBriefVO.builder()
                .userId(user.getId())
                .nickname(user.getNickname().value())
                .avatarUrl(profile != null ? profile.getAvatarUrl() : null)
                .userLevel(user.getUserLevel())
                .companion(user.isCompanion())
                .online(online)
                .mutual(mutual)
                .build();
    }

    /**
     * Published cross-domain snapshot (user-api UserDTO).
     */
    public UserDTO toUserDTO(User user, UserProfile profile) {
        UserDTO dto = new UserDTO();
        dto.setUserId(user.getId());
        dto.setAccountId(user.getAccountId());
        dto.setUserNo(user.getUserNo());
        dto.setNickname(user.getNickname().value());
        dto.setStatus(user.getStatus().name());
        dto.setRealNamed(user.isRealNamed());
        dto.setCompanion(user.isCompanion());
        dto.setMember(user.isMember());
        dto.setUserLevel(user.getUserLevel());
        dto.setGrowthValue(user.getGrowthValue());
        dto.setCreditScore(user.getCreditScore().value());
        dto.setAvatarUrl(profile != null ? profile.getAvatarUrl() : null);
        return dto;
    }

    public PrivacySettings toPrivacy(UpdatePrivacyCommand command) {
        return new PrivacySettings(
                command.homepagePublic(),
                command.profilePublic(),
                command.showOnlineStatus(),
                command.allowSearch(),
                command.allowDirectMessage(),
                command.allowFollow(),
                command.allowInvite());
    }
}
