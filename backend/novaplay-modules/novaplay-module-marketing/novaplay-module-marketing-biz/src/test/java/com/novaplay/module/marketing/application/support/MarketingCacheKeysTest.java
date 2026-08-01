package com.novaplay.module.marketing.application.support;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MarketingCacheKeysTest {
    @Test void keys() {
        assertEquals("mkt:coupon:template:1", MarketingCacheKeys.couponTemplate(1L));
        assertEquals("mkt:coupon:issue:2", MarketingCacheKeys.couponIssue(2L));
        assertEquals("mkt:coupon:stock:3", MarketingCacheKeys.couponStock(3L));
        assertEquals("mkt:coupon:user:4", MarketingCacheKeys.userCoupons(4L));
        assertEquals("mkt:lock:coupon:5", MarketingCacheKeys.couponLock(5L));
        assertEquals("mkt:membership:6", MarketingCacheKeys.membership(6L));
        assertEquals("mkt:membership:level:GOLD", MarketingCacheKeys.membershipLevel("GOLD"));
        assertEquals("mkt:growth:level:L1", MarketingCacheKeys.growthLevel("L1"));
        assertEquals("mkt:growth:user:7", MarketingCacheKeys.userGrowth(7L));
        assertEquals("mkt:task:8", MarketingCacheKeys.task(8L));
        assertEquals("mkt:task:record:9", MarketingCacheKeys.taskRecords(9L));
        assertEquals("mkt:checkin:10:2026-08-01", MarketingCacheKeys.checkInMark(10L, LocalDate.of(2026, 8, 1)));
        assertEquals("mkt:checkin:streak:11", MarketingCacheKeys.checkInStreak(11L));
        assertEquals("mkt:invite:quota:12:daily", MarketingCacheKeys.inviteQuota(12L, "daily"));
        assertEquals("mkt:point:account:13", MarketingCacheKeys.pointAccount(13L));
        assertEquals("mkt:statistics:COUPON:key1", MarketingCacheKeys.statistics("COUPON", "key1"));
        assertEquals("mkt:mq:idempotent:e1", MarketingCacheKeys.mqIdempotent("e1"));
        assertNotNull(MarketingCacheKeys.TEMPLATE_TTL);
        assertNotNull(MarketingCacheKeys.MQ_IDEMPOTENT_TTL);
    }
}
