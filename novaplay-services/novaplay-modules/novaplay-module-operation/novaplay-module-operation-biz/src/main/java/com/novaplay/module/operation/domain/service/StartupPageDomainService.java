package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.StartupPage;
import com.novaplay.module.operation.domain.repository.StartupPageRepository;

public class StartupPageDomainService {
    private final StartupPageRepository startupPageRepository;

    public StartupPageDomainService(StartupPageRepository startupPageRepository) {
        this.startupPageRepository = startupPageRepository;
    }

}
