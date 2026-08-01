package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class BanCompanionCommand {
    private Long companionId;
    private String reason;
}
