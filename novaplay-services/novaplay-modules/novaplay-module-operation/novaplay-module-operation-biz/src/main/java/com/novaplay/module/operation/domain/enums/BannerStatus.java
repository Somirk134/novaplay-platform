package com.novaplay.module.operation.domain.enums;

public enum BannerStatus {
    ONLINE, OFFLINE;

    public static BannerStatus from(String value) {
        return value == null ? OFFLINE : BannerStatus.valueOf(value);
    }
}
