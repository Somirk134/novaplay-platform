package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.RewardRecord;
import com.novaplay.module.marketing.domain.repository.RewardRecordRepository;

import java.util.Optional;

public class RewardDomainService {
    private final RewardRecordRepository rewardRecordRepository;

    public RewardDomainService(RewardRecordRepository rewardRecordRepository) {
        this.rewardRecordRepository = rewardRecordRepository;
    }

    public RewardRecord require(Long id) {
        return rewardRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }

    public Optional<RewardRecord> findByIdempotentKey(String idempotentKey) {
        return rewardRecordRepository.findByIdempotentKey(idempotentKey);
    }

    public void assertIdempotentKeyAvailable(String idempotentKey) {
        if (idempotentKey == null || idempotentKey.isBlank()) {
            return;
        }
        rewardRecordRepository.findByIdempotentKey(idempotentKey).ifPresent(r -> {
            throw new BusinessException(MarketingErrorCode.DUPLICATE_IDEMPOTENT);
        });
    }
}
