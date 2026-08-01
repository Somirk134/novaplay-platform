package com.novaplay.module.governance.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class CreateReportRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String targetType;
    private Long targetId;
    private String reportType;
    private String reason;
    private Long reporterId;
    private List<Long> evidence;
}
