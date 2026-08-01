package com.novaplay.module.governance.domain.enums;

/**
 * Dictionary: report.result (only when status=CLOSED)
 */
public enum ReportResult {
    ACCEPTED,
    REJECTED,
    CANCELLED;

    public static ReportResult from(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return ReportResult.valueOf(value.trim());
    }
}
