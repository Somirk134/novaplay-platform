package com.novaplay.common.exception;

import com.novaplay.common.enums.GlobalErrorCode;

import java.io.Serial;

/**
 * Permission denied exception (HTTP 403 semantics).
 */
public class PermissionException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    public PermissionException() {
        super(GlobalErrorCode.FORBIDDEN);
    }

    public PermissionException(String message) {
        super(GlobalErrorCode.FORBIDDEN.getCode(), message);
    }
}
