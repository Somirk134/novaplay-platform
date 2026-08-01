package com.novaplay.common.pojo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Audit metadata for sensitive operations.
 */
@Data
public class AuditInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long operatorId;
    private String operatorName;
    private String operatorIp;
    private String action;
    private String resource;
    private LocalDateTime operatedAt;
    private String traceId;
}
