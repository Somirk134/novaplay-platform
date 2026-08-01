package com.novaplay.module.search.application.command;

import lombok.Data;

@Data
public class IncrementHotKeywordCommand {
    private String keyword;
    private String searchType;
    private Long delta;
}
