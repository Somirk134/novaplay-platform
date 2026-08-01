package com.novaplay.module.auth.domain.enums;

/**
 * Third-party identity provider.
 *
 * <p>WECHAT / QQ / APPLE are documented in 003 §5.1.3. GITHUB / GOOGLE /
 * OPENID / OAUTH2 are reserved abstraction values (no SDK connected in
 * this phase); persisting them requires a documented enum extension in
 * the database design.
 */
public enum ThirdPartyProvider {

    WECHAT,
    QQ,
    APPLE,
    GITHUB,
    GOOGLE,
    OPENID,
    OAUTH2
}
