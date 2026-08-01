package com.novaplay.module.marketing.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.factory.CouponFactory;
import com.novaplay.module.marketing.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SpecificationCoverageTest {
    @Test void couponSpecification() {
        LocalDateTime now = LocalDateTime.now();
        CouponTemplate template = CouponFactory.createTemplate("T", "n", "FULL_REDUCTION", 10, 0, null, null);
        template.enable();
        CouponIssue issue = CouponIssue.create("I", 1L, 10, 1, now.minusDays(1), now.plusDays(1));
        issue.online();
        assertDoesNotThrow(() -> CouponSpecification.assertClaimable(issue, template, now));
        assertTrue(CouponSpecification.hasStock(issue));
        assertTrue(CouponSpecification.scopeMatches(template, List.of(1L)));
        assertDoesNotThrow(() -> CouponSpecification.assertPerUserLimit(0, 1));
        assertThrows(BusinessException.class, () -> CouponSpecification.assertPerUserLimit(1, 1));

        UserCoupon coupon = UserCoupon.claim(1L, 1L, 1L, "C", now, now.plusDays(1));
        assertDoesNotThrow(() -> CouponSpecification.assertApplicable(coupon, 100L, Set.of(1L), Set.of(2L), now));
        assertThrows(BusinessException.class, () ->
                CouponSpecification.assertApplicable(coupon, 0L, Set.of(), Set.of(), now));
    }

    @Test void membershipSpecification() {
        LocalDateTime now = LocalDateTime.now();
        Membership active = Membership.builder().userId(1L).levelCode("GOLD")
                .status(MembershipStatus.ACTIVE).startAt(now.minusDays(1)).endAt(now.plusDays(1)).build();
        assertTrue(MembershipSpecification.isActive(active, now));
        assertTrue(MembershipSpecification.canCancel(active));
        assertDoesNotThrow(() -> MembershipSpecification.assertNoActiveMembership(Optional.empty()));
        assertThrows(BusinessException.class, () ->
                MembershipSpecification.assertNoActiveMembership(Optional.of(active)));
    }

    @Test void taskSpecification() {
        LocalDateTime now = LocalDateTime.now();
        Task task = Task.builder().taskCode("T").status(TaskStatus.ONLINE)
                .targetValue(3).startAt(now.minusDays(1)).endAt(now.plusDays(1)).build();
        TaskRecord record = TaskRecord.builder().progress(3).status(TaskRecordStatus.IN_PROGRESS).build();
        assertTrue(TaskSpecification.isCompletable(task, record, now));
        record = TaskRecord.builder().status(TaskRecordStatus.COMPLETED).build();
        assertTrue(TaskSpecification.canReward(record));
        record = TaskRecord.builder().status(TaskRecordStatus.IN_PROGRESS).build();
        assertTrue(TaskSpecification.isInProgress(record));
    }

    @Test void inviteAndPointSpecification() {
        assertDoesNotThrow(() -> InviteSpecification.assertQuotaNotExceeded(0, 10, 100));
        assertThrows(BusinessException.class, () -> InviteSpecification.assertQuotaNotExceeded(10, 10, 100));
        assertTrue(InviteSpecification.withinDailyQuota(5, 10));
        assertFalse(InviteSpecification.withinDailyQuota(10, 10));

        PointAccount account = PointAccount.create(1L);
        account.credit(100);
        assertTrue(PointSpecification.hasSufficient(account, 50));
        assertDoesNotThrow(() -> PointSpecification.assertSufficient(account, 50));
        assertThrows(BusinessException.class, () -> PointSpecification.assertSufficient(account, 200));
    }
}
