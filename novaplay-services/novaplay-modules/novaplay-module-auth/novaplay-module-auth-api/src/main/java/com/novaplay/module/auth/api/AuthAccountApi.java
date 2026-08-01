package com.novaplay.module.auth.api;

import com.novaplay.module.auth.api.dto.AuthAccountDTO;

import java.util.Optional;

/**
 * Published API of the identity domain.
 *
 * <p>Other domains (user, risk, governance...) depend on this interface
 * only; the implementation lives in {@code novaplay-module-auth-biz}.
 * In the future microservice split this becomes a Feign contract.
 */
public interface AuthAccountApi {

    /**
     * Query an account snapshot by ID.
     */
    Optional<AuthAccountDTO> getAccount(Long accountId);

    /**
     * Whether the account exists and is allowed to login.
     */
    boolean isLoginAllowed(Long accountId);

    /**
     * Force offline all sessions of an account (e.g. governance ban).
     */
    void kickout(Long accountId);
}
