package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class UpdateOnlineCommand {
    private Long companionId;
    private String status;
    private String busyReason;
    private String deviceType;
    private String clientIp;
}
