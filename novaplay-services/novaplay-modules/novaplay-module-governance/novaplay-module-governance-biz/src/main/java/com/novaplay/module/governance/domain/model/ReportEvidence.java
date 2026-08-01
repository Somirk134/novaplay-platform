package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReportEvidence {
    private Long id;
    private Long reportId;
    private Long ossFileId;
}
