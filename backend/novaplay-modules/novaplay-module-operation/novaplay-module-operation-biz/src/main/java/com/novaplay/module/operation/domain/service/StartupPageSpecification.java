package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.model.StartupPage;
import java.time.LocalDateTime;

public final class StartupPageSpecification {
    private StartupPageSpecification() {}

    public static boolean isActive(StartupPage page, LocalDateTime now) {
        return page != null && !page.isDeleted() && page.isActive(now);
    }
}
