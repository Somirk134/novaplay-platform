package com.novaplay.module.auth.domain.model.vo;

/**
 * Token issued by the session gateway after a successful login.
 */
public record IssuedToken(String tokenValue, long timeoutSeconds) {
}
