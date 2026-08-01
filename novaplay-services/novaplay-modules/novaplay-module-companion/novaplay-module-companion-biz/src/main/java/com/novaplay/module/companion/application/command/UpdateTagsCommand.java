package com.novaplay.module.companion.application.command;

import lombok.Data;

import java.util.List;

@Data
public class UpdateTagsCommand {
    private Long companionId;
    private List<Long> tagIds;
}
