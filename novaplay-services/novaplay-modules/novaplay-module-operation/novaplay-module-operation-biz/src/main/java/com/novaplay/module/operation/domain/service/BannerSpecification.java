package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.BannerStatus;
import com.novaplay.module.operation.domain.model.Banner;
import java.time.LocalDateTime;

public final class BannerSpecification {
    private BannerSpecification() {}

    public static boolean isActive(Banner banner, LocalDateTime now) {
        return banner != null && !banner.isDeleted()
                && banner.getStatus() == BannerStatus.ONLINE
                && banner.getTimeWindow() != null
                && banner.getTimeWindow().contains(now);
    }
}
