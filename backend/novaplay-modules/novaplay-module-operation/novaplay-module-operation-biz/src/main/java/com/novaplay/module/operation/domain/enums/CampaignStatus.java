package com.novaplay.module.operation.domain.enums;

public enum CampaignStatus {
    DRAFT, ONLINE, OFFLINE, CANCELLED;

    public static CampaignStatus from(String value) {
        return value == null ? DRAFT : CampaignStatus.valueOf(value);
    }
}
