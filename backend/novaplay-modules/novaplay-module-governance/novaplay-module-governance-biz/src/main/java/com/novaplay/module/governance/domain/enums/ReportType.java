package com.novaplay.module.governance.domain.enums;

/**
 * Dictionary: report.type
 */
public enum ReportType {
    HARASSMENT,
    FRAUD,
    VIOLATION;

    public static ReportType from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("report.type required");
        }
        return ReportType.valueOf(value.trim());
    }
}
