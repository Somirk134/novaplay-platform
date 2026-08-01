package com.novaplay.module.companion.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.CompanionStatistics;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.repository.CompanionStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CompanionStatisticsApplicationService {

    private final CompanionRepository companionRepository;
    private final CompanionStatisticsRepository statisticsRepository;
    private final CompanionCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public void recordOrderCompleted(Long companionId, long income) {
        companionRepository.findById(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        CompanionStatistics stats = statisticsRepository.findByCompanionId(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        stats.recordOrderCompleted(income);
        statisticsRepository.update(stats);
        cacheGateway.evictStatistics(companionId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordReview(Long companionId, BigDecimal rating) {
        companionRepository.findById(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        CompanionStatistics stats = statisticsRepository.findByCompanionId(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        stats.recordReview(rating);
        statisticsRepository.update(stats);
        cacheGateway.evictStatistics(companionId);
    }
}
