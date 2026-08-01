package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class UpdateAcceptCommand {
    private Long companionId;
    private String acceptMode;
    private String acceptStatus;
    private Integer maxConcurrentOrders;
    private String autoAcceptGameIds;
    private String autoAcceptTimeRange;
}
