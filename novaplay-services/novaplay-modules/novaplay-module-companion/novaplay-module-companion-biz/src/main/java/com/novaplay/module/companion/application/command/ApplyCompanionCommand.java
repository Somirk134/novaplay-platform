package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class ApplyCompanionCommand {
    private Long userId;
    private String applyReason;
}
