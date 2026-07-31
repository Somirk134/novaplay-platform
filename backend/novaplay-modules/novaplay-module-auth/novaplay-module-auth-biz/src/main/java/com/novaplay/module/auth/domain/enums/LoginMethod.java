package com.novaplay.module.auth.domain.enums;

/**
 * Concrete login method used to route the login strategy.
 *
 * <p>Only PHONE_PASSWORD / EMAIL_PASSWORD are fully implemented in this
 * phase; the rest are reserved abstractions:
 * <ul>
 *   <li>USERNAME_PASSWORD - auth_account has no username column (DB gap)</li>
 *   <li>SMS_CODE / EMAIL_CODE - real SMS/email channels not connected</li>
 *   <li>THIRD_PARTY - OAuth SDKs not connected</li>
 * </ul>
 */
public enum LoginMethod {

    PHONE_PASSWORD(LoginType.PASSWORD),
    EMAIL_PASSWORD(LoginType.PASSWORD),
    USERNAME_PASSWORD(LoginType.PASSWORD),
    SMS_CODE(LoginType.SMS),
    EMAIL_CODE(LoginType.SMS),
    THIRD_PARTY(LoginType.THIRD);

    private final LoginType loginType;

    LoginMethod(LoginType loginType) {
        this.loginType = loginType;
    }

    /**
     * Login type recorded into auth_login_log for this method.
     */
    public LoginType toLoginType() {
        return loginType;
    }
}
