package com.novaplay.module.auth.api.event;

/**
 * Published routing keys of identity domain events on the unified
 * domain-event exchange ({@code novaplay.domain.events}).
 *
 * <p>Consumer domains bind queues with these routing keys.
 */
public final class AuthEventTopics {

    private AuthEventTopics() {
    }

    public static final String LOGIN_SUCCEEDED = "auth.login.succeeded";
    public static final String LOGIN_FAILED = "auth.login.failed";
    public static final String PASSWORD_CHANGED = "auth.password.changed";
    public static final String ACCOUNT_LOCKED = "auth.account.locked";
    /** Reserved: published when registration is implemented. */
    public static final String ACCOUNT_REGISTERED = "auth.account.registered";
}
