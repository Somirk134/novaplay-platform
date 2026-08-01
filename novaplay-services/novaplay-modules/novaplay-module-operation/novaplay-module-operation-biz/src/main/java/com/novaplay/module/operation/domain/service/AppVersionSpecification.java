package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.AppVersionStatus;
import com.novaplay.module.operation.domain.model.AppVersion;

public final class AppVersionSpecification {
    private AppVersionSpecification() {}

    public static boolean isEffective(AppVersion version) {
        return version != null && !version.isDeleted()
                && (version.getStatus() == AppVersionStatus.GRAY
                || version.getStatus() == AppVersionStatus.RELEASED);
    }
}
