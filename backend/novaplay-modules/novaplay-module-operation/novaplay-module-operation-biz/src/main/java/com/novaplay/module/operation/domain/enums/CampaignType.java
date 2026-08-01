package com.novaplay.module.operation.domain.enums;

public enum CampaignType {
    CUSTOM, ORDER, PAYMENT, SIGN_IN;

    public static CampaignType from(String value) {
        return value == null ? CUSTOM : CampaignType.valueOf(value);
    }
}
