package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.SensitiveWord;
import com.novaplay.module.operation.domain.repository.SensitiveWordRepository;

public class SensitiveWordDomainService {
    private final SensitiveWordRepository sensitiveWordRepository;

    public SensitiveWordDomainService(SensitiveWordRepository sensitiveWordRepository) {
        this.sensitiveWordRepository = sensitiveWordRepository;
    }

    public SensitiveWord require(Long id) {
        return sensitiveWordRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.SENSITIVE_WORD_NOT_FOUND));
    }

}
