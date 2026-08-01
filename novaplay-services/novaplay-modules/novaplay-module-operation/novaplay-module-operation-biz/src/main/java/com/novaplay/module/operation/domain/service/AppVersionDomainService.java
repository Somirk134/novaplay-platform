package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.AppVersion;
import com.novaplay.module.operation.domain.repository.AppVersionRepository;

public class AppVersionDomainService {
    private final AppVersionRepository appVersionRepository;

    public AppVersionDomainService(AppVersionRepository appVersionRepository) {
        this.appVersionRepository = appVersionRepository;
    }

    public AppVersion require(Long id) {
        return appVersionRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.APP_VERSION_NOT_FOUND));
    }

}
