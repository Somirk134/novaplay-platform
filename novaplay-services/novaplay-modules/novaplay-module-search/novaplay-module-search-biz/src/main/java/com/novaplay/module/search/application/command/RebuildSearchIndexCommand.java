package com.novaplay.module.search.application.command;

import lombok.Data;

@Data
public class RebuildSearchIndexCommand {
    private String indexName;
}
