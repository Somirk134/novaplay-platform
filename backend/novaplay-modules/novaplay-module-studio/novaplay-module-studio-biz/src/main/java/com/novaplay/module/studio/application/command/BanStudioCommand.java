package com.novaplay.module.studio.application.command;

import lombok.Data;

@Data
public class BanStudioCommand {
    private Long studioId;
    private String reason;
}
