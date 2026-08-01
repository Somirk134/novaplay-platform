package com.novaplay.module.user.domain.repository;

import com.novaplay.module.user.domain.model.UserProfile;

import java.util.Optional;

/**
 * User profile repository (user_profile, 1:1 with user_user).
 */
public interface UserProfileRepository {

    Optional<UserProfile> findByUserId(Long userId);

    UserProfile save(UserProfile profile);

    void update(UserProfile profile);
}
