package com.novaplay.module.governance.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CreateReportResponse implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reportId;
    private String status;
    private String targetType;
    private Long targetId;
    private LocalDateTime createdAt;
}
