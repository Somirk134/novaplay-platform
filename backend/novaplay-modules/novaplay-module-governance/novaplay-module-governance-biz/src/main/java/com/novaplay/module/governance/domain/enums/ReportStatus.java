package com.novaplay.module.governance.domain.enums;

/**
 * Dictionary: report.status
 */
public enum ReportStatus {
    PENDING,
    IN_REVIEW,
    CLOSED;

    public static ReportStatus from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("report.status required");
        }
        return ReportStatus.valueOf(value.trim());
    }

    public boolean isTerminal() {
        return this == CLOSED;
    }
}
