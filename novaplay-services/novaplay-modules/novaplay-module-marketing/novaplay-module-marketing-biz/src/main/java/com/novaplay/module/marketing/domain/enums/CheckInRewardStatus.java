package com.novaplay.module.marketing.domain.enums;

public enum CheckInRewardStatus {
    PENDING,
    GRANTED,
    FAILED;

    public static CheckInRewardStatus from(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        return CheckInRewardStatus.valueOf(value);
    }
}
