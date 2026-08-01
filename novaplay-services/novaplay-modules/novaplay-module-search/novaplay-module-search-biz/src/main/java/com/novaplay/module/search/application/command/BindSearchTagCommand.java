package com.novaplay.module.search.application.command;

import lombok.Data;

@Data
public class BindSearchTagCommand {
    private Long tagId;
    private String targetType;
    private Long targetId;
}
