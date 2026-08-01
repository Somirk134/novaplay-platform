package com.novaplay.module.studio.application.command;

import lombok.Data;

@Data
public class ApplyStudioCommand {
    private Long userId;
    private String studioName;
    private String applyReason;
}
