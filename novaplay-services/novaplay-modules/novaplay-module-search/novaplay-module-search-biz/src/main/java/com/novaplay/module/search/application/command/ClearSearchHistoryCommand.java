package com.novaplay.module.search.application.command;

import lombok.Data;

@Data
public class ClearSearchHistoryCommand {
    private Long userId;
}
