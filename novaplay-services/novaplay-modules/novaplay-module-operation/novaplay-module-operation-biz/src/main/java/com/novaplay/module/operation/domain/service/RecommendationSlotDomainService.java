package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.RecommendationSlot;
import com.novaplay.module.operation.domain.repository.RecommendationSlotRepository;

public class RecommendationSlotDomainService {
    private final RecommendationSlotRepository slotRepository;

    public RecommendationSlotDomainService(RecommendationSlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    public RecommendationSlot requireByCode(String slotCode) {
        return slotRepository.findBySlotCode(slotCode).orElseThrow(() -> new BusinessException(OperationErrorCode.RECOMMEND_SLOT_NOT_FOUND));
    }

}
