package com.novaplay.module.governance.application.query;

import lombok.Data;

@Data
public class ReviewStatisticsQuery {
    private String targetType; private Long targetId;
}
