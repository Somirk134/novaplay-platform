package com.novaplay.module.governance.application.command;

import lombok.Data;
import java.util.List;

@Data
public class CreateReportCommand {
    private String targetType;
    private Long targetId;
    private String reportType;
    private String reason;
    private Long reporterId;
    private List<Long> evidence;
}
