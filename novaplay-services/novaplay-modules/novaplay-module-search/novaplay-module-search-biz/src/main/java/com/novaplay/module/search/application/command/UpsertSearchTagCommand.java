package com.novaplay.module.search.application.command;

import lombok.Data;

@Data
public class UpsertSearchTagCommand {
    private String tagCode;
    private String tagName;
    private String status;
}
