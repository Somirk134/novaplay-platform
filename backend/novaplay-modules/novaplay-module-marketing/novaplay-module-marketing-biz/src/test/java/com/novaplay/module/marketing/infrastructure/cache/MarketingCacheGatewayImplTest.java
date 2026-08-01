package com.novaplay.module.marketing.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.marketing.application.support.MarketingCacheKeys;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.enums.CouponIssueStatus;
import com.novaplay.module.marketing.domain.enums.MembershipStatus;
import com.novaplay.module.marketing.domain.factory.CouponFactory;
import com.novaplay.module.marketing.domain.factory.PointFactory;
import com.novaplay.module.marketing.domain.model.CouponIssue;
import com.novaplay.module.marketing.domain.model.CouponTemplate;
import com.novaplay.module.marketing.domain.model.MarketingStatistics;
import com.novaplay.module.marketing.domain.model.Membership;
import com.novaplay.module.marketing.domain.model.PointAccount;
import com.novaplay.module.marketing.domain.model.Task;
import com.novaplay.module.marketing.domain.model.UserGrowth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarketingCacheGatewayImplTest {

    @Mock private CacheService cacheService;
    @Mock private ObjectProvider<com.novaplay.common.lock.DistributedLockService> distributedLockServiceProvider;
    @Mock private ObjectProvider<StringRedisTemplate> stringRedisTemplateProvider;
    private MarketingCacheGatewayImpl gateway;

    @BeforeEach
    void setUp() {
        gateway = new MarketingCacheGatewayImpl(cacheService, distributedLockServiceProvider, stringRedisTemplateProvider);
    }

    @Test void evictOperations() {
        gateway.evictCouponTemplate(1L);
        verify(cacheService).delete(MarketingCacheKeys.couponTemplate(1L));
        gateway.evictCouponIssue(2L);
        verify(cacheService).delete(MarketingCacheKeys.couponIssue(2L));
        gateway.evictCouponStock(3L);
        verify(cacheService).delete(MarketingCacheKeys.couponStock(3L));
        gateway.evictUserCoupons(4L);
        verify(cacheService).delete(MarketingCacheKeys.userCoupons(4L));
        gateway.evictMembership(5L);
        verify(cacheService).delete(MarketingCacheKeys.membership(5L));
        gateway.evictMembershipLevel("GOLD");
        verify(cacheService).delete(MarketingCacheKeys.membershipLevel("GOLD"));
        gateway.evictGrowthLevel("L1");
        verify(cacheService).delete(MarketingCacheKeys.growthLevel("L1"));
        gateway.evictUserGrowth(6L);
        verify(cacheService).delete(MarketingCacheKeys.userGrowth(6L));
        gateway.evictTask(7L);
        verify(cacheService).delete(MarketingCacheKeys.task(7L));
        gateway.evictTaskRecords(8L);
        verify(cacheService).delete(MarketingCacheKeys.taskRecords(8L));
        gateway.evictCheckIn(9L, LocalDate.now());
        gateway.evictCheckInStreak(9L);
        gateway.evictInviteQuota(10L);
        gateway.evictPointAccount(11L);
        gateway.evictStatistics(StatisticsDimension.COUPON, "key");
        gateway.evictCouponTemplate(null);
    }

    @Test void mqIdempotency() {
        when(cacheService.get("mkt:mq:idempotent:e1", String.class)).thenReturn(Optional.of("1"));
        assertFalse(gateway.tryMarkMqProcessed("e1"));
        when(cacheService.get("mkt:mq:idempotent:e2", String.class)).thenReturn(Optional.empty());
        when(cacheService.exists("mkt:mq:idempotent:e2")).thenReturn(false);
        assertTrue(gateway.tryMarkMqProcessed("e2"));
        verify(cacheService).set("mkt:mq:idempotent:e2", "1", MarketingCacheKeys.MQ_IDEMPOTENT_TTL);
    }

    @Test void cacheAsideReadsAndWrites() {
        CouponTemplate template = CouponFactory.createTemplate("T", "n", "FULL_REDUCTION", 10, 0, null, null);
        when(cacheService.get(MarketingCacheKeys.couponTemplate(1L), CouponTemplate.class)).thenReturn(Optional.of(template));
        assertTrue(gateway.getCouponTemplate(1L).isPresent());
        gateway.putCouponTemplate(1L, template);
        verify(cacheService).set(MarketingCacheKeys.couponTemplate(1L), template, MarketingCacheKeys.TEMPLATE_TTL);

        PointAccount account = PointFactory.createAccount(1L);
        gateway.putPointAccount(1L, account);
        verify(cacheService).set(MarketingCacheKeys.pointAccount(1L), account, MarketingCacheKeys.POINT_TTL);

        MarketingStatistics stats = MarketingStatistics.of(StatisticsDimension.COUPON, "k", "claimed", 5L, LocalDate.now());
        gateway.putStatistics(StatisticsDimension.COUPON, "k", stats);
        verify(cacheService).set(MarketingCacheKeys.statistics("COUPON", "k"), stats, MarketingCacheKeys.STATISTICS_TTL);

        UserGrowth growth = UserGrowth.create(1L, GrowthOwnerType.USER, "L1", java.time.LocalDateTime.now());
        gateway.putUserGrowth(1L, GrowthOwnerType.USER, growth);
        verify(cacheService).set(MarketingCacheKeys.userGrowth(1L), growth, MarketingCacheKeys.GROWTH_TTL);
    }

    @Test void couponStockWithRedisSetNx() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> ops = mock(ValueOperations.class);
        when(stringRedisTemplateProvider.getIfAvailable()).thenReturn(redis);
        when(redis.opsForValue()).thenReturn(ops);
        when(ops.setIfAbsent(eq("mkt:mq:idempotent:e3"), eq("1"), eq(MarketingCacheKeys.MQ_IDEMPOTENT_TTL)))
                .thenReturn(true);
        assertTrue(gateway.tryMarkMqProcessed("e3"));
        when(ops.setIfAbsent(eq("mkt:mq:idempotent:e4"), eq("1"), eq(MarketingCacheKeys.MQ_IDEMPOTENT_TTL)))
                .thenReturn(false);
        assertFalse(gateway.tryMarkMqProcessed("e4"));
    }

    @Test void couponStockWithRedis() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> ops = mock(ValueOperations.class);
        when(stringRedisTemplateProvider.getIfAvailable()).thenReturn(redis);
        when(redis.opsForValue()).thenReturn(ops);
        gateway.initCouponStock(1L, 100);
        when(ops.decrement(MarketingCacheKeys.couponStock(1L))).thenReturn(5L);
        assertTrue(gateway.tryDecrCouponStock(1L));
        when(ops.decrement(MarketingCacheKeys.couponStock(1L))).thenReturn(-1L);
        assertFalse(gateway.tryDecrCouponStock(1L));
        gateway.incrCouponStock(1L);
        verify(ops, atLeastOnce()).increment(MarketingCacheKeys.couponStock(1L));
    }

    @Test void couponStockWithoutRedis() {
        gateway.initCouponStock(1L, 100);
        verify(cacheService).set(MarketingCacheKeys.couponStock(1L), 100, MarketingCacheKeys.ISSUE_TTL);
        when(cacheService.get(MarketingCacheKeys.couponStock(1L), Integer.class)).thenReturn(Optional.of(5));
        assertTrue(gateway.tryDecrCouponStock(1L));
        gateway.incrCouponStock(1L);
    }

    @Test void additionalCacheOps() {
        CouponIssue issue = CouponIssue.builder().id(1L).issueCode("I1").templateId(1L)
                .totalCount(10).remainingCount(10).status(CouponIssueStatus.ONLINE).build();
        gateway.putCouponIssue(1L, issue);
        verify(cacheService).set(MarketingCacheKeys.couponIssue(1L), issue, MarketingCacheKeys.ISSUE_TTL);

        Membership membership = Membership.builder().userId(1L).levelCode("GOLD")
                .status(MembershipStatus.ACTIVE).build();
        gateway.putMembership(1L, membership);
        verify(cacheService).set(MarketingCacheKeys.membership(1L), membership, MarketingCacheKeys.MEMBERSHIP_TTL);

        gateway.putCheckInMark(1L, LocalDate.now(), true);
        gateway.putCheckInStreak(1L, 5);
        gateway.putInviteQuotaCount(1L, "daily", 3L);
        gateway.putTask(1L, Task.builder().id(1L).taskCode("TK").build());
        gateway.putTaskRecords(1L, List.of());
        gateway.putUserCoupons(1L, List.of());

        when(cacheService.get(MarketingCacheKeys.checkInStreak(1L), Integer.class)).thenReturn(Optional.of(5));
        assertTrue(gateway.getCheckInStreak(1L).isPresent());
        when(cacheService.get(MarketingCacheKeys.inviteQuota(1L, "daily"), Long.class)).thenReturn(Optional.of(3L));
        assertTrue(gateway.getInviteQuotaCount(1L, "daily").isPresent());

        com.novaplay.common.lock.DistributedLockService lockService = mock(com.novaplay.common.lock.DistributedLockService.class);
        when(distributedLockServiceProvider.getIfAvailable()).thenReturn(lockService);
        when(lockService.executeWithLock(anyString(), any(), any(), any())).thenReturn("ok");
        assertEquals("ok", gateway.executeWithCouponLock(1L, () -> "ok"));
        when(lockService.tryLock(anyString(), any(), any())).thenReturn(true);
        assertTrue(gateway.tryLockCoupon(1L));
        gateway.unlockCoupon(1L);
        verify(lockService, atLeastOnce()).unlock(anyString());
    }
}
