package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.factory.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DomainAggregatesCoverageTest {

    @Test void couponLifecycle() {
        CouponTemplate template = CouponFactory.createTemplate("T1", "name", "FULL_REDUCTION",
                100L, 50L, "FIXED_DAYS", "ALL");
        assertEquals(CouponTemplateStatus.DRAFT, template.getStatus());
        template.enable();
        assertTrue(template.isEnabled());
        template.update("n2", 200L, 100L, 500L, ValidType.FIXED_DAYS, 7,
                null, null, ScopeType.ALL, null, "desc", null);
        template.disable();
        assertThrows(BusinessException.class, () -> template.update("x", 1L, 1L, null,
                null, null, null, null, null, null, null, null));
        CouponTemplate disabled = CouponTemplate.builder().templateCode("T2").templateName("n")
                .couponType(CouponType.FULL_REDUCTION).discountValue(10).thresholdAmount(0)
                .validType(ValidType.FIXED_DAYS).scopeType(ScopeType.ALL)
                .status(CouponTemplateStatus.DISABLED).build();
        disabled.enable();
        assertThrows(BusinessException.class, disabled::enable);

        LocalDateTime now = LocalDateTime.now();
        CouponIssue issue = CouponIssue.create("I1", 1L, 10, 2, now.minusDays(1), now.plusDays(1));
        issue.online();
        assertTrue(issue.isClaimable(now));
        issue.claimStock();
        issue.releaseStock();
        issue.offline();
        assertThrows(BusinessException.class, issue::offline);
        CouponIssue noStock = CouponIssue.builder().issueCode("I2").templateId(1L)
                .totalCount(1).claimedCount(1).remainingCount(0).perUserLimit(1)
                .issueStartAt(now.minusDays(1)).issueEndAt(now.plusDays(1))
                .status(CouponIssueStatus.ONLINE).build();
        assertThrows(BusinessException.class, noStock::claimStock);

        UserCoupon coupon = UserCoupon.claim(1L, 2L, 3L, "CU001", now, now.plusDays(7));
        assertTrue(coupon.isAvailable(now));
        coupon.lock(100L, now);
        coupon.redeem(100L, 50L, "key1", now);
        UserCoupon c2 = UserCoupon.claim(1L, 2L, 3L, "CU002", now, now.plusDays(7));
        c2.lock(200L, now);
        c2.redeem(200L, 50L, "key1", now);
        UserCoupon c3 = UserCoupon.claim(1L, 2L, 3L, "CU003", now, now.plusDays(7));
        c3.cancel();
        UserCoupon c4 = UserCoupon.claim(1L, 2L, 3L, "CU004", now, now.minusDays(1));
        assertThrows(BusinessException.class, () -> c4.lock(1L, now));
        UserCoupon locked = UserCoupon.builder().userId(1L).templateId(2L).issueId(3L)
                .couponCode("CU005").status(CouponStatus.LOCKED).lockOrderId(99L).build();
        locked.unlock();
        assertThrows(BusinessException.class, () -> locked.redeem(99L, 10L, "k", now));
        UserCoupon used = UserCoupon.builder().status(CouponStatus.USED).build();
        assertThrows(BusinessException.class, () -> used.expire(now));
    }

    @Test void membershipTaskCheckInInvitePointGrowthOutbox() {
        LocalDateTime now = LocalDateTime.now();
        Membership membership = Membership.createPending(1L, "GOLD", now, now.plusYears(1), "ORD1");
        membership.activate(now);
        assertTrue(membership.isActive(now));
        membership.enableAutoRenew();
        membership.disableAutoRenew();
        membership.renew(now.plusYears(2), "priv");
        membership.expire(now);
        Membership pending = Membership.createPending(2L, "SILVER", now, now.plusYears(1), null);
        pending.cancel();
        Membership expiredMembership = Membership.builder().userId(3L).levelCode("BRONZE")
                .status(MembershipStatus.EXPIRED).build();
        assertThrows(BusinessException.class, expiredMembership::cancel);

        Task task = TaskFactory.create("TK1", "task", "DAILY", 3, "POINT", "10");
        task.online();
        assertTrue(task.isActive(now));
        task.update("t2", 5, RewardType.POINT, "20", now.minusDays(1), now.plusDays(1), 1);
        task.offline();

        TaskRecord record = TaskRecord.start(1L, 10L);
        record.progress(2, 3);
        record.progress(2, 3);
        record.reward(now);
        assertThrows(BusinessException.class, () -> record.reward(now));
        TaskRecord expired = TaskRecord.start(1L, 11L);
        expired.expire();
        assertThrows(BusinessException.class, () -> expired.reward(now));

        CheckInRecord checkIn = CheckInFactory.checkIn(1L, LocalDate.now(), 3);
        checkIn.assignReward(RewardType.POINT, "10");
        checkIn.markRewardGranted();
        assertTrue(checkIn.isRewardGranted());
        CheckInRecord failed = CheckInFactory.checkIn(2L, LocalDate.now(), 1);
        failed.markRewardFailed();

        InviteRecord invite = InviteFactory.create(1L, "APP", now);
        invite.accept(2L, now);
        assertTrue(invite.isSuccessful());
        invite.markRewardGranted();
        InviteRecord successInvite = InviteFactory.create(3L, "WEB", now);
        successInvite.accept(4L, now);
        assertThrows(BusinessException.class, () -> successInvite.expire(now));

        PointAccount account = PointAccount.create(1L);
        account.credit(100);
        account.debit(30);
        account.freeze(20);
        account.unfreeze(20);
        account.freezeAccount();
        assertThrows(BusinessException.class, () -> account.debit(1));
        account.unfreezeAccount();
        assertThrows(BusinessException.class, () -> account.debit(200));

        PointRecord pointRecord = PointFactory.createRecord(1L, 1L, "EARN", 10, 110, "TASK", "1", "k1");
        assertEquals(110, pointRecord.getBalanceAfter());

        RewardRecord reward = RewardFactory.create(1L, "POINT", "TASK", "1", "{}", "rk1");
        reward.markSuccess();
        reward.markSuccess();
        RewardRecord reward2 = RewardFactory.create(2L, "POINT", "TASK", "2", "{}", "rk2");
        reward2.markFailed();
        assertThrows(BusinessException.class, reward2::markSuccess);

        UserGrowth growth = UserGrowth.create(1L, GrowthOwnerType.USER, "L1", now);
        growth.adjust(50, "L2", now);
        growth.upgradeLevel("L3", now);

        GrowthLevel level = GrowthLevel.create("L1", "Level 1", 10, GrowthOwnerType.USER);
        assertTrue(level.matches(10));
        level.update("Level 1", 10, 100, "{}", 1);
        level.disable();
        assertFalse(level.matches(10));
        level.enable();
        level.assertMonotonicThreshold(5);
        assertThrows(BusinessException.class, () -> level.assertMonotonicThreshold(100));

        MarketingStatistics stats = MarketingStatistics.of(StatisticsDimension.COUPON, "k", "claimed", 5L, LocalDate.now());
        stats.increment(3);
        stats.updateMetric(20);

        MarketingOutboxEvent outbox = MarketingOutboxEvent.builder().eventId("e1").eventType("CouponClaimed")
                .routingKey("marketing.coupon.claimed").payload("{}").status(OutboxStatus.PENDING).retryCount(0).build();
        outbox.markSent(now);
        outbox.markFailed("err", now.plusMinutes(1));
        outbox.resetPending(now.plusMinutes(2));
        outbox.markDead("DLQ");
        assertEquals(OutboxStatus.DEAD, outbox.getStatus());

        for (MarketingErrorCode code : MarketingErrorCode.values()) assertNotNull(code.getMessage());
        assertEquals(CouponType.FULL_REDUCTION, CouponType.from(null));
        assertEquals(ValidType.FIXED_DAYS, ValidType.from(null));
        assertEquals(ScopeType.ALL, ScopeType.from(null));
        assertEquals(CouponTemplateStatus.DRAFT, CouponTemplateStatus.from(null));
        assertEquals(CouponIssueStatus.DRAFT, CouponIssueStatus.from(null));
        assertEquals(CouponStatus.AVAILABLE, CouponStatus.from(null));
        assertEquals(MembershipStatus.PENDING, MembershipStatus.from(null));
        assertEquals(TaskStatus.DRAFT, TaskStatus.from(null));
        assertEquals(TaskRecordStatus.IN_PROGRESS, TaskRecordStatus.from(null));
        assertEquals(RewardType.COUPON, RewardType.from(null));
        assertEquals(OutboxStatus.PENDING, OutboxStatus.from(null));
    }
}
