package com.novaplay.module.search.application.vo;

import lombok.Data;

@Data
public class SearchHistoryVO {
    private String keyword;
    private Long total;
    private String text;
    private String type;
    private Long historyId;
    private Long hotScore;
    private Integer rank;
}
