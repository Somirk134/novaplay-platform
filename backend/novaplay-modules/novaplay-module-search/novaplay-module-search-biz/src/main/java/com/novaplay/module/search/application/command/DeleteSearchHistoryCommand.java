package com.novaplay.module.search.application.command;

import lombok.Data;

@Data
public class DeleteSearchHistoryCommand {
    private Long userId;
    private Long historyId;
}
