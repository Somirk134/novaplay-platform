package com.novaplay.module.governance.domain.enums;

/**
 * Dictionary: gov.target_type
 */
public enum ReportTargetType {
    REVIEW(true),
    POST(true),
    COMMENT(true),
    USER(false),
    MESSAGE(false),
    VOICE(false),
    LIVE(false);

    private final boolean enabled;

    ReportTargetType(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public static ReportTargetType from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("gov.target_type required");
        }
        return ReportTargetType.valueOf(value.trim());
    }
}
