package com.novaplay.module.governance.application.command;

import lombok.Data;

@Data
public class CancelReportCommand {
    private Long reportId;
    private Long reporterId;
}
