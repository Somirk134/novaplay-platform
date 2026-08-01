package com.novaplay.module.user.api;

import com.novaplay.module.user.api.dto.UserDTO;

import java.util.Optional;

/**
 * Published API of the user domain.
 *
 * <p>Other domains (companion, order, social...) depend on this interface
 * only; the implementation lives in {@code novaplay-module-user-biz}.
 * In the future microservice split this becomes a Feign contract.
 */
public interface UserApi {

    /**
     * Query a user snapshot by user ID.
     */
    Optional<UserDTO> getUser(Long userId);

    /**
     * Query a user snapshot by the identity account ID.
     */
    Optional<UserDTO> getUserByAccountId(Long accountId);

    /**
     * Whether the user exists and is in NORMAL status.
     */
    boolean isActive(Long userId);
}
