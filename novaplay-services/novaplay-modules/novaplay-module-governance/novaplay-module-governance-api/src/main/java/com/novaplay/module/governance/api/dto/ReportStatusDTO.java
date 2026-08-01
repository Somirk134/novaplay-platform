package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReportStatusDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reportId;
    private Long reviewId;
    private String reportType;
    private String status;
}
