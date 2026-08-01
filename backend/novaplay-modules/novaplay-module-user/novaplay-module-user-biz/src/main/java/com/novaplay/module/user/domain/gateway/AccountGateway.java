package com.novaplay.module.user.domain.gateway;

/**
 * Anti-corruption port to the identity domain. Backed by
 * {@code AuthAccountApi} in infrastructure; the domain layer never sees
 * identity types directly.
 */
public interface AccountGateway {

    /**
     * Whether the backing account exists and may login.
     */
    boolean isLoginAllowed(Long accountId);

    /**
     * Force-offline every session of the account (used on deactivation).
     */
    void kickout(Long accountId);
}
