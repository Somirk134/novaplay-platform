package com.novaplay.module.marketing.domain.factory;

import com.novaplay.module.marketing.domain.enums.CouponStatus;
import com.novaplay.module.marketing.domain.enums.InviteStatus;
import com.novaplay.module.marketing.domain.enums.TaskRecordStatus;
import com.novaplay.module.marketing.domain.enums.TaskStatus;
import com.novaplay.module.marketing.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class FactoryCoverageTest {
    @Test void couponFactory() {
        CouponTemplate template = CouponFactory.createTemplate("T1", "name", "FULL_REDUCTION", 100, 50, null, null);
        assertEquals("T1", template.getTemplateCode());
        CouponIssue issue = CouponFactory.createIssue("I1", 1L, 100, 2,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        assertEquals(100, issue.getTotalCount());
        UserCoupon coupon = CouponFactory.claimCoupon(1L, 2L, 3L, LocalDateTime.now(), LocalDateTime.now().plusDays(7));
        assertNotNull(coupon.getCouponCode());
        assertTrue(coupon.getCouponCode().startsWith("CU"));
        assertEquals(CouponStatus.AVAILABLE, coupon.getStatus());
    }

    @Test void membershipFactory() {
        LocalDateTime now = LocalDateTime.now();
        Membership pending = MembershipFactory.createPending(1L, "GOLD", now, now.plusYears(1), "ORD1");
        assertNotNull(pending);
        Membership active = MembershipFactory.grantActive(2L, "SILVER", now, now.plusYears(1), "{}", "ORD2", now);
        assertTrue(active.isActive(now));
    }

    @Test void taskFactory() {
        Task task = TaskFactory.create("TK1", "task", "DAILY", 0, "POINT", "10");
        assertEquals(1, task.getTargetValue());
        assertEquals(TaskStatus.DRAFT, task.getStatus());
        TaskRecord record = TaskFactory.startRecord(1L, 10L);
        assertEquals(TaskRecordStatus.IN_PROGRESS, record.getStatus());
    }

    @Test void checkInFactory() {
        CheckInRecord record = CheckInFactory.checkIn(1L, LocalDate.now(), 0);
        assertEquals(1, record.getContinuousDays());
        assertEquals(1, CheckInFactory.resolveContinuousDays(LocalDate.now(), null, 0));
        LocalDate today = LocalDate.of(2026, 8, 1);
        assertEquals(4, CheckInFactory.resolveContinuousDays(today, today.minusDays(1), 3));
        assertEquals(1, CheckInFactory.resolveContinuousDays(today, today.minusDays(2), 3));
    }

    @Test void inviteFactory() {
        InviteRecord record = InviteFactory.create(1L, "APP", LocalDateTime.now());
        assertNotNull(record.getInviteCode());
        assertTrue(record.getInviteCode().startsWith("INV"));
        assertEquals(InviteStatus.PENDING, record.getStatus());
    }

    @Test void pointAndRewardFactory() {
        PointAccount account = PointFactory.createAccount(1L);
        assertEquals(0, account.getAvailablePoints());
        PointRecord pointRecord = PointFactory.createRecord(1L, 1L, "EARN", 10, 10, "TASK", "1", "k1");
        assertEquals(10, pointRecord.getPoints());
        RewardRecord reward = RewardFactory.create(1L, "POINT", "TASK", "1", "{}", "rk1");
        assertNotNull(reward.getIdempotentKey());
    }
}
