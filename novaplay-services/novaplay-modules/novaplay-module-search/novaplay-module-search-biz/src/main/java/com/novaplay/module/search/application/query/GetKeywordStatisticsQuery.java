package com.novaplay.module.search.application.query;

import lombok.Data;

@Data
public class GetKeywordStatisticsQuery {
    private String keyword;
    private String startDate;
    private String endDate;
}
