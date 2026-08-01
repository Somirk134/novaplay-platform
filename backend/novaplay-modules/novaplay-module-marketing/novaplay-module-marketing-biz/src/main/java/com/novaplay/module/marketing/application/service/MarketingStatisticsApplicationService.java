package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.MarketingStatistics;
import com.novaplay.module.marketing.domain.repository.MarketingStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingStatisticsApplicationService {
    private final MarketingStatisticsRepository statisticsRepository;
    private final MarketingCacheGateway cacheGateway;

    public CouponStatisticsDTO getCouponStatistics(GetCouponStatisticsQuery query) {
        LocalDate statDate = resolveStatDate(query.getStatDateFrom(), query.getStatDateTo());
        String statKey = resolveCouponStatKey(query.getTemplateId(), query.getIssueId());
        CouponStatisticsDTO dto = new CouponStatisticsDTO();
        dto.setTemplateId(query.getTemplateId());
        dto.setIssueId(query.getIssueId());
        dto.setClaimedCount(metricValue(StatisticsDimension.COUPON, statKey, "claimed", statDate));
        dto.setRedeemedCount(metricValue(StatisticsDimension.COUPON, statKey, "redeemed", statDate));
        dto.setTotalDiscountAmount(metricValue(StatisticsDimension.COUPON, statKey, "total_discount", statDate));
        return dto;
    }

    public MembershipStatisticsDTO getMembershipStatistics(GetMembershipStatisticsQuery query) {
        LocalDate statDate = resolveStatDate(query.getStatDateFrom(), query.getStatDateTo());
        String statKey = query.getLevelCode() == null ? "ALL" : query.getLevelCode();
        MembershipStatisticsDTO dto = new MembershipStatisticsDTO();
        dto.setLevelCode(query.getLevelCode());
        dto.setActiveCount(metricValue(StatisticsDimension.MEMBERSHIP, statKey, "active", statDate));
        dto.setNewCount(metricValue(StatisticsDimension.MEMBERSHIP, statKey, "new", statDate));
        dto.setExpiredCount(metricValue(StatisticsDimension.MEMBERSHIP, statKey, "expired", statDate));
        dto.setCancelledCount(metricValue(StatisticsDimension.MEMBERSHIP, statKey, "cancelled", statDate));
        return dto;
    }

    public TaskStatisticsDTO getTaskStatistics(GetTaskStatisticsQuery query) {
        LocalDate statDate = resolveStatDate(query.getStatDateFrom(), query.getStatDateTo());
        String statKey = query.getTaskId() == null ? "ALL" : String.valueOf(query.getTaskId());
        TaskStatisticsDTO dto = new TaskStatisticsDTO();
        dto.setTaskId(query.getTaskId());
        dto.setCompletedCount(metricValue(StatisticsDimension.TASK, statKey, "completed", statDate));
        dto.setRewardedCount(metricValue(StatisticsDimension.TASK, statKey, "rewarded", statDate));
        dto.setInProgressCount(metricValue(StatisticsDimension.TASK, statKey, "in_progress", statDate));
        dto.setParticipationCount(metricValue(StatisticsDimension.TASK, statKey, "participation", statDate));
        return dto;
    }

    public MarketingOverviewDTO getMarketingOverview(GetMarketingOverviewQuery query) {
        LocalDate statDate = resolveStatDate(query.getStatDateFrom(), query.getStatDateTo());
        MarketingOverviewDTO dto = new MarketingOverviewDTO();
        dto.setTotalCouponsClaimed(sumByMetric(StatisticsDimension.COUPON, "claimed", statDate));
        dto.setTotalCouponsRedeemed(sumByMetric(StatisticsDimension.COUPON, "redeemed", statDate));
        dto.setActiveMemberships(metricValue(StatisticsDimension.MEMBERSHIP, "ALL", "active", statDate));
        dto.setCheckInsToday(metricValue(StatisticsDimension.CHECKIN, "ALL", "completed", statDate));
        dto.setInvitesSucceeded(metricValue(StatisticsDimension.INVITE, "ALL", "succeeded", statDate));
        return dto;
    }

    private long metricValue(StatisticsDimension dimension, String statKey, String metricCode, LocalDate statDate) {
        return cacheGateway.getStatistics(dimension, statKey)
                .filter(s -> metricCode.equals(s.getMetricCode())
                        && (statDate == null || statDate.equals(s.getStatDate())))
                .map(MarketingStatistics::getMetricValue)
                .orElseGet(() -> statisticsRepository.findByKey(dimension, statKey, metricCode, statDate)
                        .map(MarketingStatistics::getMetricValue)
                        .orElse(0L));
    }

    private long sumByMetric(StatisticsDimension dimension, String metricCode, LocalDate statDate) {
        List<MarketingStatistics> rows = statisticsRepository.findByDimension(dimension, statDate);
        return rows.stream()
                .filter(s -> metricCode.equals(s.getMetricCode()))
                .mapToLong(MarketingStatistics::getMetricValue)
                .sum();
    }

    private String resolveCouponStatKey(Long templateId, Long issueId) {
        if (issueId != null) {
            return "issue:" + issueId;
        }
        if (templateId != null) {
            return "template:" + templateId;
        }
        return "ALL";
    }

    private LocalDate resolveStatDate(LocalDate from, LocalDate to) {
        if (to != null) {
            return to;
        }
        if (from != null) {
            return from;
        }
        return LocalDate.now();
    }
}
