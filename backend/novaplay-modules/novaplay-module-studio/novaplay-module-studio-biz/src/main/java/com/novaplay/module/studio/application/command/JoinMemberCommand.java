package com.novaplay.module.studio.application.command;

import lombok.Data;

@Data
public class JoinMemberCommand {
    private Long studioId;
    private Long companionId;
    private Integer shareRatio;
}
