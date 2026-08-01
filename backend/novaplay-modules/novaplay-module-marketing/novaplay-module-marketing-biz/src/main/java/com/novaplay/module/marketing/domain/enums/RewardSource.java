package com.novaplay.module.marketing.domain.enums;

public enum RewardSource {
    TASK,
    CHECKIN,
    INVITE,
    ORDER,
    CAMPAIGN;

    public static RewardSource from(String value) {
        if (value == null || value.isBlank()) {
            return TASK;
        }
        return RewardSource.valueOf(value);
    }
}
