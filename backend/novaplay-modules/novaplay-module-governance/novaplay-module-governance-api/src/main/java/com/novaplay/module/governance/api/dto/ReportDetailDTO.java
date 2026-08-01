package com.novaplay.module.governance.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReportDetailDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reportId;
    private String targetType;
    private Long targetId;
    private String reportType;
    private String reason;
    private Long reporterId;
    private List<Long> evidence;
    private String status;
    private String result;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime closedAt;
}
