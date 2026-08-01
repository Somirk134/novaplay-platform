package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.PointAccount;
import com.novaplay.module.marketing.domain.repository.PointAccountRepository;
import com.novaplay.module.marketing.domain.repository.PointRecordRepository;

import java.util.Optional;

public class PointDomainService {
    private final PointAccountRepository pointAccountRepository;
    private final PointRecordRepository pointRecordRepository;

    public PointDomainService(PointAccountRepository pointAccountRepository,
                              PointRecordRepository pointRecordRepository) {
        this.pointAccountRepository = pointAccountRepository;
        this.pointRecordRepository = pointRecordRepository;
    }

    public PointAccount requireAccount(Long userId) {
        return pointAccountRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.POINT_INSUFFICIENT));
    }

    public Optional<PointAccount> findAccount(Long userId) {
        return pointAccountRepository.findByUserId(userId);
    }

    public void assertIdempotentKeyAvailable(String idempotentKey) {
        if (idempotentKey == null || idempotentKey.isBlank()) {
            return;
        }
        pointRecordRepository.findByIdempotentKey(idempotentKey).ifPresent(r -> {
            throw new BusinessException(MarketingErrorCode.DUPLICATE_IDEMPOTENT);
        });
    }
}
