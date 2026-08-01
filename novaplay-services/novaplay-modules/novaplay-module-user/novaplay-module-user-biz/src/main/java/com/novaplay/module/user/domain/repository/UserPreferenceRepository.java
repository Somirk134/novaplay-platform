package com.novaplay.module.user.domain.repository;

import com.novaplay.module.user.domain.model.UserPreference;

import java.util.Optional;

/**
 * Notification/privacy preference repository (user_preference, 1:1 with
 * user_user).
 */
public interface UserPreferenceRepository {

    Optional<UserPreference> findByUserId(Long userId);

    UserPreference save(UserPreference preference);

    void update(UserPreference preference);
}
