package com.novaplay.module.marketing.application.assembler;

import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.factory.*;
import com.novaplay.module.marketing.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MarketingAssemblerCoverageTest {
    @Test void assembleAll() {
        LocalDateTime now = LocalDateTime.now();
        UserCoupon coupon = CouponFactory.claimCoupon(1L, 2L, 3L, now, now.plusDays(7));
        assertNotNull(MarketingAssembler.toUserCouponDTO(coupon));
        assertNull(MarketingAssembler.toUserCouponDTO(null));

        CouponTemplate template = CouponFactory.createTemplate("T", "n", "FULL_REDUCTION", 10, 0, null, null);
        assertNotNull(MarketingAssembler.toCouponTemplateDTO(template));

        CouponIssue issue = CouponFactory.createIssue("I", 1L, 10, 1, now, now.plusDays(1));
        assertNotNull(MarketingAssembler.toCouponIssueDTO(issue));
        assertNotNull(MarketingAssembler.toClaimCouponResponse(coupon));

        Membership membership = MembershipFactory.grantActive(1L, "GOLD", now, now.plusYears(1), "{}", null, now);
        assertNotNull(MarketingAssembler.toMembershipDTO(membership));

        GrowthLevel level = GrowthLevel.create("L1", "Level 1", 0, GrowthOwnerType.USER);
        assertNotNull(MarketingAssembler.toMembershipLevelDTO(level));
        assertNotNull(MarketingAssembler.toGrowthLevelDTO(level));

        UserGrowth growth = UserGrowth.create(1L, GrowthOwnerType.USER, "L1", now);
        assertNotNull(MarketingAssembler.toUserGrowthDTO(growth));

        Task task = TaskFactory.create("TK", "task", "DAILY", 3, "POINT", "10");
        assertNotNull(MarketingAssembler.toTaskDTO(task));

        TaskRecord record = TaskFactory.startRecord(1L, 10L);
        assertNotNull(MarketingAssembler.toTaskRecordDTO(record));
        assertNotNull(MarketingAssembler.toTaskProgressDTO(record, task));

        assertNotNull(MarketingAssembler.toCheckInStatusDTO(true, 5, LocalDate.now()));
        CheckInRecord checkIn = CheckInFactory.checkIn(1L, LocalDate.now(), 3);
        assertNotNull(MarketingAssembler.toCheckInResponse(checkIn, false));
        assertNotNull(MarketingAssembler.toCheckInRecordDTO(checkIn));

        InviteRecord invite = InviteFactory.create(1L, "APP", now);
        assertNotNull(MarketingAssembler.toInviteRecordDTO(invite));

        PointAccount account = PointFactory.createAccount(1L);
        assertNotNull(MarketingAssembler.toPointAccountDTO(account));
        PointRecord pointRecord = PointFactory.createRecord(1L, 1L, "EARN", 10, 10, "TASK", "1", "k1");
        assertNotNull(MarketingAssembler.toPointRecordDTO(pointRecord));
    }
}
