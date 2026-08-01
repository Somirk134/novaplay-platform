package com.novaplay.common.exception;

import com.novaplay.common.enums.GlobalErrorCode;

import java.io.Serial;

/**
 * Rate limit exceeded exception (HTTP 429 semantics).
 */
public class RateLimitException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    public RateLimitException() {
        super(GlobalErrorCode.TOO_MANY_REQUESTS);
    }

    public RateLimitException(String message) {
        super(GlobalErrorCode.TOO_MANY_REQUESTS.getCode(), message);
    }
}
