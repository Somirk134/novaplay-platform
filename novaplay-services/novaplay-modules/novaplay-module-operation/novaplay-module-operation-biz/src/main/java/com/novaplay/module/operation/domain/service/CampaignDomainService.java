package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.Campaign;
import com.novaplay.module.operation.domain.repository.CampaignRepository;

public class CampaignDomainService {
    private final CampaignRepository campaignRepository;

    public CampaignDomainService(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    public Campaign require(Long id) {
        return campaignRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.CAMPAIGN_NOT_FOUND));
    }
    public Campaign requireByCode(String code) {
        return campaignRepository.findByCode(code).orElseThrow(() -> new BusinessException(OperationErrorCode.CAMPAIGN_NOT_FOUND));
    }

}
