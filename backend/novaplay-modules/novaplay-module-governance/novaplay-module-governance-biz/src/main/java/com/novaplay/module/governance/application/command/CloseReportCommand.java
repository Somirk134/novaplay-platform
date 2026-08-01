package com.novaplay.module.governance.application.command;

import lombok.Data;

@Data
public class CloseReportCommand {
    private Long reportId;
    private Long operatorId;
    /** ACCEPTED or REJECTED */
    private String result;
}
