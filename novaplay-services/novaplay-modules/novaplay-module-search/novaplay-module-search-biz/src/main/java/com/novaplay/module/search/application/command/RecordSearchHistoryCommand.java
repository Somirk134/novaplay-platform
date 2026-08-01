package com.novaplay.module.search.application.command;

import lombok.Data;

@Data
public class RecordSearchHistoryCommand {
    private Long userId;
    private String keyword;
    private String searchType;
    private String clientType;
}
