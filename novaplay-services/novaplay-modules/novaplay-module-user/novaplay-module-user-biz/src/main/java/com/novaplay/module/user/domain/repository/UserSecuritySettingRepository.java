package com.novaplay.module.user.domain.repository;

import com.novaplay.module.user.domain.model.UserSecuritySetting;

import java.util.Optional;

/**
 * Security settings repository (user_security_setting, 1:1 with user_user).
 */
public interface UserSecuritySettingRepository {

    Optional<UserSecuritySetting> findByUserId(Long userId);

    UserSecuritySetting save(UserSecuritySetting setting);

    void update(UserSecuritySetting setting);
}
