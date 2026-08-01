package com.novaplay.module.governance.application.command;

import lombok.Data;

@Data
public class AcceptReportCommand {
    private Long reportId;
    private Long operatorId;
}
