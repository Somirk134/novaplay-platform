package com.novaplay.module.marketing.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.lock.DistributedLockService;
import com.novaplay.module.marketing.application.support.MarketingCacheKeys;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingCacheGatewayImpl implements MarketingCacheGateway {
    private static final Duration LOCK_WAIT = Duration.ofSeconds(3);
    private static final Duration LOCK_LEASE = Duration.ofSeconds(30);

    private final CacheService cacheService;
    private final ObjectProvider<DistributedLockService> distributedLockServiceProvider;
    private final ObjectProvider<StringRedisTemplate> stringRedisTemplateProvider;

    @Override public void evictCouponTemplate(Long templateId) {
        if (templateId != null) cacheService.delete(MarketingCacheKeys.couponTemplate(templateId));
    }
    @Override public Optional<CouponTemplate> getCouponTemplate(Long templateId) {
        return templateId == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.couponTemplate(templateId), CouponTemplate.class);
    }
    @Override public void putCouponTemplate(Long templateId, CouponTemplate template) {
        if (templateId != null && template != null) {
            cacheService.set(MarketingCacheKeys.couponTemplate(templateId), template, MarketingCacheKeys.TEMPLATE_TTL);
        }
    }

    @Override public void evictCouponIssue(Long issueId) {
        if (issueId != null) cacheService.delete(MarketingCacheKeys.couponIssue(issueId));
    }
    @Override public void evictCouponStock(Long issueId) {
        if (issueId != null) cacheService.delete(MarketingCacheKeys.couponStock(issueId));
    }
    @Override public void initCouponStock(Long issueId, int totalCount) {
        if (issueId == null) return;
        StringRedisTemplate redis = stringRedisTemplateProvider.getIfAvailable();
        String key = MarketingCacheKeys.couponStock(issueId);
        if (redis != null) {
            redis.opsForValue().set(key, String.valueOf(totalCount));
        } else {
            cacheService.set(key, totalCount, MarketingCacheKeys.ISSUE_TTL);
        }
    }
    @Override public boolean tryDecrCouponStock(Long issueId) {
        if (issueId == null) return false;
        String key = MarketingCacheKeys.couponStock(issueId);
        StringRedisTemplate redis = stringRedisTemplateProvider.getIfAvailable();
        if (redis != null) {
            Long remaining = redis.opsForValue().decrement(key);
            if (remaining == null || remaining < 0) {
                if (remaining != null && remaining < 0) redis.opsForValue().increment(key);
                return false;
            }
            return true;
        }
        Integer current = cacheService.get(key, Integer.class).orElse(0);
        if (current <= 0) return false;
        cacheService.set(key, current - 1, MarketingCacheKeys.ISSUE_TTL);
        return true;
    }
    @Override public void incrCouponStock(Long issueId) {
        if (issueId == null) return;
        String key = MarketingCacheKeys.couponStock(issueId);
        StringRedisTemplate redis = stringRedisTemplateProvider.getIfAvailable();
        if (redis != null) {
            redis.opsForValue().increment(key);
        } else {
            int current = cacheService.get(key, Integer.class).orElse(0);
            cacheService.set(key, current + 1, MarketingCacheKeys.ISSUE_TTL);
        }
    }
    @Override public Optional<CouponIssue> getCouponIssue(Long issueId) {
        return issueId == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.couponIssue(issueId), CouponIssue.class);
    }
    @Override public void putCouponIssue(Long issueId, CouponIssue issue) {
        if (issueId != null && issue != null) {
            cacheService.set(MarketingCacheKeys.couponIssue(issueId), issue, MarketingCacheKeys.ISSUE_TTL);
        }
    }

    @Override public void evictUserCoupons(Long userId) {
        if (userId != null) cacheService.delete(MarketingCacheKeys.userCoupons(userId));
    }
    @Override public Optional<List<UserCoupon>> getUserCoupons(Long userId) {
        return userId == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.userCoupons(userId), List.class).map(v -> (List<UserCoupon>) v);
    }
    @Override public void putUserCoupons(Long userId, List<UserCoupon> coupons) {
        if (userId != null && coupons != null) {
            cacheService.set(MarketingCacheKeys.userCoupons(userId), coupons, MarketingCacheKeys.USER_COUPON_TTL);
        }
    }

    @Override public void evictMembership(Long userId) {
        if (userId != null) cacheService.delete(MarketingCacheKeys.membership(userId));
    }
    @Override public Optional<Membership> getMembership(Long userId) {
        return userId == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.membership(userId), Membership.class);
    }
    @Override public void putMembership(Long userId, Membership membership) {
        if (userId != null && membership != null) {
            cacheService.set(MarketingCacheKeys.membership(userId), membership, MarketingCacheKeys.MEMBERSHIP_TTL);
        }
    }

    @Override public void evictMembershipLevel(String levelCode) {
        if (levelCode != null) cacheService.delete(MarketingCacheKeys.membershipLevel(levelCode));
    }
    @Override public Optional<GrowthLevel> getMembershipLevel(String levelCode) {
        return levelCode == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.membershipLevel(levelCode), GrowthLevel.class);
    }
    @Override public void putMembershipLevel(String levelCode, GrowthLevel level) {
        if (levelCode != null && level != null) {
            cacheService.set(MarketingCacheKeys.membershipLevel(levelCode), level, MarketingCacheKeys.LEVEL_TTL);
        }
    }

    @Override public void evictGrowthLevel(String levelCode) {
        if (levelCode != null) cacheService.delete(MarketingCacheKeys.growthLevel(levelCode));
    }
    @Override public Optional<GrowthLevel> getGrowthLevel(String levelCode) {
        return levelCode == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.growthLevel(levelCode), GrowthLevel.class);
    }
    @Override public void putGrowthLevel(String levelCode, GrowthLevel level) {
        if (levelCode != null && level != null) {
            cacheService.set(MarketingCacheKeys.growthLevel(levelCode), level, MarketingCacheKeys.LEVEL_TTL);
        }
    }

    @Override public void evictUserGrowth(Long userId) {
        if (userId != null) cacheService.delete(MarketingCacheKeys.userGrowth(userId));
    }
    @Override public Optional<UserGrowth> getUserGrowth(Long userId, GrowthOwnerType ownerType) {
        if (userId == null) return Optional.empty();
        return cacheService.get(MarketingCacheKeys.userGrowth(userId), UserGrowth.class)
                .filter(g -> ownerType == null || g.getOwnerType() == ownerType);
    }
    @Override public void putUserGrowth(Long userId, GrowthOwnerType ownerType, UserGrowth userGrowth) {
        if (userId != null && userGrowth != null) {
            cacheService.set(MarketingCacheKeys.userGrowth(userId), userGrowth, MarketingCacheKeys.GROWTH_TTL);
        }
    }

    @Override public void evictTask(Long taskId) {
        if (taskId != null) cacheService.delete(MarketingCacheKeys.task(taskId));
    }
    @Override public Optional<Task> getTask(Long taskId) {
        return taskId == null ? Optional.empty() : cacheService.get(MarketingCacheKeys.task(taskId), Task.class);
    }
    @Override public void putTask(Long taskId, Task task) {
        if (taskId != null && task != null) cacheService.set(MarketingCacheKeys.task(taskId), task, MarketingCacheKeys.TASK_TTL);
    }

    @Override public void evictTaskRecords(Long userId) {
        if (userId != null) cacheService.delete(MarketingCacheKeys.taskRecords(userId));
    }
    @Override public Optional<List<TaskRecord>> getTaskRecords(Long userId) {
        return userId == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.taskRecords(userId), List.class).map(v -> (List<TaskRecord>) v);
    }
    @Override public void putTaskRecords(Long userId, List<TaskRecord> records) {
        if (userId != null && records != null) {
            cacheService.set(MarketingCacheKeys.taskRecords(userId), records, MarketingCacheKeys.TASK_RECORD_TTL);
        }
    }

    @Override public void evictCheckIn(Long userId, LocalDate date) {
        if (userId != null && date != null) cacheService.delete(MarketingCacheKeys.checkInMark(userId, date));
    }
    @Override public void evictCheckInStreak(Long userId) {
        if (userId != null) cacheService.delete(MarketingCacheKeys.checkInStreak(userId));
    }
    @Override public Optional<Boolean> getCheckInMark(Long userId, LocalDate date) {
        return userId == null || date == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.checkInMark(userId, date), Boolean.class);
    }
    @Override public void putCheckInMark(Long userId, LocalDate date, boolean checkedIn) {
        if (userId != null && date != null) {
            cacheService.set(MarketingCacheKeys.checkInMark(userId, date), checkedIn, Duration.ofDays(1));
        }
    }
    @Override public Optional<Integer> getCheckInStreak(Long userId) {
        return userId == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.checkInStreak(userId), Integer.class);
    }
    @Override public void putCheckInStreak(Long userId, int streak) {
        if (userId != null) cacheService.set(MarketingCacheKeys.checkInStreak(userId), streak, MarketingCacheKeys.CHECKIN_STREAK_TTL);
    }

    @Override public void evictInviteQuota(Long userId) {
        if (userId != null) cacheService.delete(MarketingCacheKeys.inviteQuota(userId, "daily"));
    }
    @Override public Optional<Long> getInviteQuotaCount(Long userId, String quotaType) {
        return userId == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.inviteQuota(userId, quotaType), Long.class);
    }
    @Override public void putInviteQuotaCount(Long userId, String quotaType, long count) {
        if (userId != null && quotaType != null) {
            cacheService.set(MarketingCacheKeys.inviteQuota(userId, quotaType), count, MarketingCacheKeys.INVITE_QUOTA_TTL);
        }
    }

    @Override public void evictPointAccount(Long userId) {
        if (userId != null) cacheService.delete(MarketingCacheKeys.pointAccount(userId));
    }
    @Override public Optional<PointAccount> getPointAccount(Long userId) {
        return userId == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.pointAccount(userId), PointAccount.class);
    }
    @Override public void putPointAccount(Long userId, PointAccount account) {
        if (userId != null && account != null) {
            cacheService.set(MarketingCacheKeys.pointAccount(userId), account, MarketingCacheKeys.POINT_TTL);
        }
    }

    @Override public void evictStatistics(StatisticsDimension dimension, String key) {
        if (dimension != null && key != null) cacheService.delete(MarketingCacheKeys.statistics(dimension.name(), key));
    }
    @Override public Optional<MarketingStatistics> getStatistics(StatisticsDimension dimension, String key) {
        return dimension == null || key == null ? Optional.empty()
                : cacheService.get(MarketingCacheKeys.statistics(dimension.name(), key), MarketingStatistics.class);
    }
    @Override public void putStatistics(StatisticsDimension dimension, String key, MarketingStatistics statistics) {
        if (dimension != null && key != null && statistics != null) {
            cacheService.set(MarketingCacheKeys.statistics(dimension.name(), key), statistics, MarketingCacheKeys.STATISTICS_TTL);
        }
    }

    @Override public boolean tryMarkMqProcessed(String eventId) {
        String key = MarketingCacheKeys.mqIdempotent(eventId);
        StringRedisTemplate redis = stringRedisTemplateProvider.getIfAvailable();
        if (redis != null) {
            Boolean created = redis.opsForValue().setIfAbsent(key, "1", MarketingCacheKeys.MQ_IDEMPOTENT_TTL);
            return Boolean.TRUE.equals(created);
        }
        return cacheService.get(key, String.class).isEmpty()
                && markMqProcessedFallback(key);
    }

    private boolean markMqProcessedFallback(String key) {
        if (cacheService.exists(key)) {
            return false;
        }
        cacheService.set(key, "1", MarketingCacheKeys.MQ_IDEMPOTENT_TTL);
        return true;
    }

    @Override
    public <T> T executeWithCouponLock(Long userCouponId, Supplier<T> action) {
        DistributedLockService lockService = distributedLockServiceProvider.getIfAvailable();
        if (lockService == null) {
            return action.get();
        }
        return lockService.executeWithLock(
                MarketingCacheKeys.couponLock(userCouponId), LOCK_WAIT, LOCK_LEASE, action);
    }

    public boolean tryLockCoupon(Long userCouponId) {
        DistributedLockService lockService = distributedLockServiceProvider.getIfAvailable();
        if (lockService == null) {
            return true;
        }
        return lockService.tryLock(
                MarketingCacheKeys.couponLock(userCouponId), LOCK_WAIT, LOCK_LEASE);
    }

    public void unlockCoupon(Long userCouponId) {
        DistributedLockService lockService = distributedLockServiceProvider.getIfAvailable();
        if (lockService != null) {
            lockService.unlock(MarketingCacheKeys.couponLock(userCouponId));
        }
    }
}
