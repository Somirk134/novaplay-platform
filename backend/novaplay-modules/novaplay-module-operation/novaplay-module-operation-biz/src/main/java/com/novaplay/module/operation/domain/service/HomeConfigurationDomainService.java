package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.HomeConfiguration;
import com.novaplay.module.operation.domain.repository.HomeConfigurationRepository;

public class HomeConfigurationDomainService {
    private final HomeConfigurationRepository homeConfigurationRepository;

    public HomeConfigurationDomainService(HomeConfigurationRepository homeConfigurationRepository) {
        this.homeConfigurationRepository = homeConfigurationRepository;
    }

    public HomeConfiguration requirePublished(String channel) {
        return homeConfigurationRepository.findPublishedByChannel(channel)
                .orElseThrow(() -> new BusinessException(OperationErrorCode.HOME_CONFIG_NOT_FOUND));
    }

}
