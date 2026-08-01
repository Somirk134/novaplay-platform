package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.model.CompanionStatistics;
import com.novaplay.module.companion.domain.repository.CompanionStatisticsRepository;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionStatisticsDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionStatisticsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionStatisticsRepositoryImpl implements CompanionStatisticsRepository {

    private final CompanionStatisticsMapper mapper;

    @Override
    public Optional<CompanionStatistics> findByCompanionId(Long companionId) {
        CompanionStatisticsDO d = mapper.selectOne(Wrappers.lambdaQuery(CompanionStatisticsDO.class)
                .eq(CompanionStatisticsDO::getCompanionId, companionId).last("LIMIT 1"));
        if (d == null) return Optional.empty();
        return Optional.of(CompanionStatistics.builder()
                .id(d.getId()).companionId(d.getCompanionId())
                .avgRating(d.getAvgRating()).reviewCount(d.getReviewCount() == null ? 0 : d.getReviewCount())
                .orderCount(d.getOrderCount() == null ? 0 : d.getOrderCount())
                .completedOrderCount(d.getCompletedOrderCount() == null ? 0 : d.getCompletedOrderCount())
                .totalIncome(d.getTotalIncome() == null ? 0L : d.getTotalIncome())
                .monthIncome(d.getMonthIncome() == null ? 0L : d.getMonthIncome())
                .creditScore(d.getCreditScore() == null ? 100 : d.getCreditScore())
                .responseRate(d.getResponseRate() == null ? new BigDecimal("100.00") : d.getResponseRate())
                .avgResponseSeconds(d.getAvgResponseSeconds() == null ? 0 : d.getAvgResponseSeconds())
                .completionRate(d.getCompletionRate() == null ? new BigDecimal("100.00") : d.getCompletionRate())
                .refundRate(d.getRefundRate() == null ? BigDecimal.ZERO : d.getRefundRate())
                .growthValue(d.getGrowthValue() == null ? 0 : d.getGrowthValue())
                .companionLevel(d.getCompanionLevel() == null ? 1 : d.getCompanionLevel())
                .lastOrderAt(d.getLastOrderAt()).statsUpdatedAt(d.getStatsUpdatedAt())
                .build());
    }

    @Override
    public CompanionStatistics save(CompanionStatistics statistics) {
        CompanionStatisticsDO d = toDO(statistics);
        mapper.insert(d);
        return findByCompanionId(statistics.getCompanionId()).orElse(statistics);
    }

    @Override
    public void update(CompanionStatistics statistics) {
        CompanionStatisticsDO d = toDO(statistics);
        d.setId(statistics.getId());
        mapper.updateById(d);
    }

    private CompanionStatisticsDO toDO(CompanionStatistics s) {
        CompanionStatisticsDO d = new CompanionStatisticsDO();
        d.setCompanionId(s.getCompanionId());
        d.setAvgRating(s.getAvgRating());
        d.setReviewCount(s.getReviewCount());
        d.setOrderCount(s.getOrderCount());
        d.setCompletedOrderCount(s.getCompletedOrderCount());
        d.setTotalIncome(s.getTotalIncome());
        d.setMonthIncome(s.getMonthIncome());
        d.setCreditScore(s.getCreditScore());
        d.setResponseRate(s.getResponseRate());
        d.setAvgResponseSeconds(s.getAvgResponseSeconds());
        d.setCompletionRate(s.getCompletionRate());
        d.setRefundRate(s.getRefundRate());
        d.setGrowthValue(s.getGrowthValue());
        d.setCompanionLevel(s.getCompanionLevel());
        d.setLastOrderAt(s.getLastOrderAt());
        d.setStatsUpdatedAt(s.getStatsUpdatedAt());
        return d;
    }
}
