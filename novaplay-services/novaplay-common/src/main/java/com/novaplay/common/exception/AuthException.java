package com.novaplay.common.exception;

import com.novaplay.common.enums.GlobalErrorCode;

import java.io.Serial;

/**
 * Authentication exception (HTTP 401 semantics).
 */
public class AuthException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    public AuthException() {
        super(GlobalErrorCode.UNAUTHORIZED);
    }

    public AuthException(String message) {
        super(GlobalErrorCode.UNAUTHORIZED.getCode(), message);
    }
}
