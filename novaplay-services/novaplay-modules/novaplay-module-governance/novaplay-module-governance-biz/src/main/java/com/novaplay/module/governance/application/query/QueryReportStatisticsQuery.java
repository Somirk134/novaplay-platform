package com.novaplay.module.governance.application.query;

import lombok.Data;

@Data
public class QueryReportStatisticsQuery {
    private String targetType;
    private Long targetId;
}
