package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.HomeConfigStatus;
import com.novaplay.module.operation.domain.model.HomeConfiguration;

public final class HomeConfigurationSpecification {
    private HomeConfigurationSpecification() {}

    public static boolean isPublished(HomeConfiguration config) {
        return config != null && !config.isDeleted()
                && config.getStatus() == HomeConfigStatus.PUBLISHED;
    }
}
