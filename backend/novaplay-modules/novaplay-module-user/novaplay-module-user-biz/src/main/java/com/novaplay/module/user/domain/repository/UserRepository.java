package com.novaplay.module.user.domain.repository;

import com.novaplay.module.user.domain.model.User;

import java.util.Optional;

/**
 * User aggregate repository (user_user).
 */
public interface UserRepository {

    Optional<User> findById(Long id);

    Optional<User> findByAccountId(Long accountId);

    Optional<User> findByUserNo(String userNo);

    /**
     * Insert a new user and return it with the generated ID.
     */
    User save(User user);

    void update(User user);
}
