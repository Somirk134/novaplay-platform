package com.novaplay.module.studio.application.command;

import lombok.Data;

@Data
public class ChangeLeaderCommand {
    private Long studioId;
    private Long newOwnerCompanionId;
}
