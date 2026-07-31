package com.novaplay.common.exception;

import com.novaplay.common.enums.GlobalErrorCode;
import lombok.Getter;

import java.io.Serial;

/**
 * System-level exception for infrastructure failures.
 */
@Getter
public class SystemException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int code;

    public SystemException(String message) {
        super(message);
        this.code = GlobalErrorCode.INTERNAL_ERROR.getCode();
    }

    public SystemException(String message, Throwable cause) {
        super(message, cause);
        this.code = GlobalErrorCode.INTERNAL_ERROR.getCode();
    }

    public SystemException(GlobalErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }
}
