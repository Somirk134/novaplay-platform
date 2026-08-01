package com.novaplay.module.auth.domain.enums;

/**
 * Account lifecycle status, persisted as string code (003 §5.1.1).
 */
public enum AccountStatus {

    NORMAL,
    BANNED,
    DEACTIVATED;

    public boolean isLoginAllowed() {
        return this == NORMAL;
    }
}
