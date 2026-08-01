package com.novaplay.framework.es.exception;

import com.novaplay.common.enums.GlobalErrorCode;
import com.novaplay.common.exception.BusinessException;

import java.io.Serial;

/**
 * Elasticsearch search operation failure.
 */
public class SearchException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    public SearchException(String message) {
        super(GlobalErrorCode.SERVICE_UNAVAILABLE, message);
    }

    public SearchException(String message, Throwable cause) {
        super(GlobalErrorCode.SERVICE_UNAVAILABLE, cause);
    }
}
