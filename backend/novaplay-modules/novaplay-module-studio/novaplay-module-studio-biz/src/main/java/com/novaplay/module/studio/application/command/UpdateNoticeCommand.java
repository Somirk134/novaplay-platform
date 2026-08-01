package com.novaplay.module.studio.application.command;

import lombok.Data;

@Data
public class UpdateNoticeCommand {
    private Long studioId;
    private String notice;
}
