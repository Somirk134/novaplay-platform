package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionStatistics;

import java.util.Optional;

public interface CompanionStatisticsRepository {
    Optional<CompanionStatistics> findByCompanionId(Long companionId);
    CompanionStatistics save(CompanionStatistics statistics);
    void update(CompanionStatistics statistics);
}
