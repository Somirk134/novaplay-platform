package com.novaplay.module.user.application.support;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.model.UserProfile;
import com.novaplay.module.user.domain.model.UserSecuritySetting;
import com.novaplay.module.user.domain.repository.UserPreferenceRepository;
import com.novaplay.module.user.domain.repository.UserProfileRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.domain.repository.UserSecuritySettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Shared lookup helper turning "absent" into the unified domain errors,
 * so every application service loads aggregates the same way.
 */
@Component
@RequiredArgsConstructor
public class UserFinder {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final UserSecuritySettingRepository securitySettingRepository;

    public User loadUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
    }

    public UserProfile loadProfile(Long userId) {
        return userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.PROFILE_NOT_FOUND));
    }

    /**
     * Preference with self-healing: legacy users without a row get the
     * defaults persisted on first access.
     */
    public UserPreference loadOrInitPreference(Long userId) {
        return userPreferenceRepository.findByUserId(userId)
                .orElseGet(() -> userPreferenceRepository.save(UserPreference.defaultsFor(userId)));
    }

    /**
     * Security settings with self-healing: legacy users without a row get
     * the defaults persisted on first access.
     */
    public UserSecuritySetting loadOrInitSecuritySetting(Long userId) {
        return securitySettingRepository.findByUserId(userId)
                .orElseGet(() -> securitySettingRepository.save(UserSecuritySetting.defaultsFor(userId)));
    }
}
