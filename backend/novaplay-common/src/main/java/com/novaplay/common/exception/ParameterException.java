package com.novaplay.common.exception;

import com.novaplay.common.enums.GlobalErrorCode;

import java.io.Serial;

/**
 * Parameter validation exception (HTTP 400 semantics).
 */
public class ParameterException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ParameterException(String message) {
        super(GlobalErrorCode.BAD_REQUEST.getCode(), message);
    }
}
