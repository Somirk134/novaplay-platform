package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionStatistics {

    private Long id;
    private Long companionId;
    private BigDecimal avgRating;
    private int reviewCount;
    private int orderCount;
    private int completedOrderCount;
    private long totalIncome;
    private long monthIncome;
    private int creditScore;
    private BigDecimal responseRate;
    private int avgResponseSeconds;
    private BigDecimal completionRate;
    private BigDecimal refundRate;
    private int growthValue;
    private int companionLevel;
    private LocalDateTime lastOrderAt;
    private LocalDateTime statsUpdatedAt;

    public static CompanionStatistics empty(Long companionId) {
        return CompanionStatistics.builder()
                .companionId(companionId)
                .avgRating(new BigDecimal("5.00"))
                .reviewCount(0)
                .orderCount(0)
                .completedOrderCount(0)
                .totalIncome(0L)
                .monthIncome(0L)
                .creditScore(100)
                .responseRate(new BigDecimal("100.00"))
                .avgResponseSeconds(0)
                .completionRate(new BigDecimal("100.00"))
                .refundRate(BigDecimal.ZERO)
                .growthValue(0)
                .companionLevel(1)
                .build();
    }

    public void recordOrderCompleted(long income) {
        this.orderCount++;
        this.completedOrderCount++;
        this.totalIncome += income;
        this.monthIncome += income;
        this.lastOrderAt = LocalDateTime.now();
        this.statsUpdatedAt = LocalDateTime.now();
    }

    public void recordReview(BigDecimal rating) {
        BigDecimal currentTotal = avgRating.multiply(BigDecimal.valueOf(reviewCount));
        this.reviewCount++;
        this.avgRating = currentTotal.add(rating)
                .divide(BigDecimal.valueOf(reviewCount), 2, java.math.RoundingMode.HALF_UP);
        this.statsUpdatedAt = LocalDateTime.now();
    }
}
