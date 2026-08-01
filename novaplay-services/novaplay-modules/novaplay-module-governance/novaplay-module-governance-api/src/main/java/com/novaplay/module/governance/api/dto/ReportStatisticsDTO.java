package com.novaplay.module.governance.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ReportStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String targetType;
    private Long targetId;
    private long pendingCount;
    private long inReviewCount;
    private long closedCount;
    private long acceptedCount;
    private LocalDateTime lastReportedAt;
}
