package com.novaplay.module.marketing.domain.enums;

public enum RewardStatus {
    PENDING,
    SUCCESS,
    FAILED;

    public static RewardStatus from(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        return RewardStatus.valueOf(value);
    }
}
