package com.novaplay.module.studio.application.command;

import lombok.Data;

@Data
public class ChangeRoleCommand {
    private Long studioId;
    private Long companionId;
    private String role;
}
