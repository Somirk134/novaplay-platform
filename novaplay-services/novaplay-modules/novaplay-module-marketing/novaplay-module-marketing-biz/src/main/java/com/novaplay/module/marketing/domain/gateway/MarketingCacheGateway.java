package com.novaplay.module.marketing.domain.gateway;

import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.model.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public interface MarketingCacheGateway {

    void evictCouponTemplate(Long templateId);
    Optional<CouponTemplate> getCouponTemplate(Long templateId);
    void putCouponTemplate(Long templateId, CouponTemplate template);

    void evictCouponIssue(Long issueId);
    void evictCouponStock(Long issueId);
    void initCouponStock(Long issueId, int totalCount);
    boolean tryDecrCouponStock(Long issueId);
    void incrCouponStock(Long issueId);
    Optional<CouponIssue> getCouponIssue(Long issueId);
    void putCouponIssue(Long issueId, CouponIssue issue);

    void evictUserCoupons(Long userId);
    Optional<List<UserCoupon>> getUserCoupons(Long userId);
    void putUserCoupons(Long userId, List<UserCoupon> coupons);

    void evictMembership(Long userId);
    Optional<Membership> getMembership(Long userId);
    void putMembership(Long userId, Membership membership);

    void evictMembershipLevel(String levelCode);
    Optional<GrowthLevel> getMembershipLevel(String levelCode);
    void putMembershipLevel(String levelCode, GrowthLevel level);

    void evictGrowthLevel(String levelCode);
    Optional<GrowthLevel> getGrowthLevel(String levelCode);
    void putGrowthLevel(String levelCode, GrowthLevel level);

    void evictUserGrowth(Long userId);
    Optional<UserGrowth> getUserGrowth(Long userId, GrowthOwnerType ownerType);
    void putUserGrowth(Long userId, GrowthOwnerType ownerType, UserGrowth userGrowth);

    void evictTask(Long taskId);
    Optional<Task> getTask(Long taskId);
    void putTask(Long taskId, Task task);

    void evictTaskRecords(Long userId);
    Optional<List<TaskRecord>> getTaskRecords(Long userId);
    void putTaskRecords(Long userId, List<TaskRecord> records);

    void evictCheckIn(Long userId, LocalDate date);
    void evictCheckInStreak(Long userId);
    Optional<Boolean> getCheckInMark(Long userId, LocalDate date);
    void putCheckInMark(Long userId, LocalDate date, boolean checkedIn);
    Optional<Integer> getCheckInStreak(Long userId);
    void putCheckInStreak(Long userId, int streak);

    void evictInviteQuota(Long userId);
    Optional<Long> getInviteQuotaCount(Long userId, String quotaType);
    void putInviteQuotaCount(Long userId, String quotaType, long count);

    void evictPointAccount(Long userId);
    Optional<PointAccount> getPointAccount(Long userId);
    void putPointAccount(Long userId, PointAccount account);

    void evictStatistics(StatisticsDimension dimension, String key);
    Optional<MarketingStatistics> getStatistics(StatisticsDimension dimension, String key);
    void putStatistics(StatisticsDimension dimension, String key, MarketingStatistics statistics);

    boolean tryMarkMqProcessed(String eventId);

    <T> T executeWithCouponLock(Long userCouponId, Supplier<T> action);
}
