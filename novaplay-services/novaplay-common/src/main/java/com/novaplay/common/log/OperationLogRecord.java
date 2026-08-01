package com.novaplay.common.log;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Operation log record produced by the operation log aspect.
 */
@Data
public class OperationLogRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long operatorId;
    private String operatorName;
    private String module;
    private String action;
    private String method;
    private String params;
    private boolean success;
    private String errorMessage;
    private long costMillis;
    private String clientIp;
    private String traceId;
    private LocalDateTime operatedAt;
}
