package com.novaplay.module.marketing.infrastructure.converter;

import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.factory.*;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MarketingPersistenceConverterTest {

    @Test void couponRoundTrip() {
        LocalDateTime now = LocalDateTime.now();
        CouponTemplate template = CouponFactory.createTemplate("T1", "name", "FULL_REDUCTION", 100, 50, null, null);
        template = CouponTemplate.builder().id(1L).templateCode("T1").templateName("name")
                .couponType(CouponType.FULL_REDUCTION).discountValue(100).thresholdAmount(50)
                .validType(ValidType.FIXED_DAYS).validDays(7).scopeType(ScopeType.ALL)
                .status(CouponTemplateStatus.ENABLED).build();
        CouponTemplateDO td = MarketingPersistenceConverter.toCouponTemplateDO(template);
        assertEquals(1L, td.getId());
        assertEquals(CouponTemplateStatus.ENABLED, MarketingPersistenceConverter.toCouponTemplate(td).getStatus());
        assertNull(MarketingPersistenceConverter.toCouponTemplateDO(null));
        assertNull(MarketingPersistenceConverter.toCouponTemplate(null));

        CouponIssue issue = CouponIssue.create("I1", 1L, 10, 2, now.minusDays(1), now.plusDays(1));
        issue = CouponIssue.builder().id(10L).issueCode("I1").templateId(1L)
                .totalCount(10).claimedCount(0).remainingCount(10).perUserLimit(2)
                .issueStartAt(now.minusDays(1)).issueEndAt(now.plusDays(1))
                .status(CouponIssueStatus.ONLINE).build();
        CouponIssueDO id = MarketingPersistenceConverter.toCouponIssueDO(issue);
        assertEquals("I1", id.getIssueCode());
        assertEquals(CouponIssueStatus.ONLINE, MarketingPersistenceConverter.toCouponIssue(id).getStatus());

        UserCoupon coupon = CouponFactory.claimCoupon(1L, 1L, 10L, now, now.plusDays(7));
        coupon = UserCoupon.builder().id(100L).userId(1L).templateId(1L).issueId(10L)
                .couponCode("CU001").status(CouponStatus.AVAILABLE).claimedAt(now).expireAt(now.plusDays(7)).build();
        UserCouponDO cd = MarketingPersistenceConverter.toUserCouponDO(coupon);
        assertEquals("CU001", cd.getCouponCode());
        assertEquals(CouponStatus.AVAILABLE, MarketingPersistenceConverter.toUserCoupon(cd).getStatus());
    }

    @Test void membershipTaskCheckInInvitePointOutbox() {
        LocalDateTime now = LocalDateTime.now();
        Membership membership = MembershipFactory.grantActive(1L, "GOLD", now, now.plusYears(1), "{}", null, now);
        membership = Membership.builder().id(1L).userId(1L).levelCode("GOLD")
                .status(MembershipStatus.ACTIVE).startAt(now).endAt(now.plusYears(1)).build();
        MembershipDO md = MarketingPersistenceConverter.toMembershipDO(membership);
        assertEquals("GOLD", md.getLevelCode());

        GrowthLevel level = GrowthLevel.create("L1", "Level 1", 0, GrowthOwnerType.USER);
        GrowthLevelDO ld = MarketingPersistenceConverter.toGrowthLevelDO(level);
        assertEquals("L1", ld.getLevelCode());

        UserGrowth growth = UserGrowth.create(1L, GrowthOwnerType.USER, "L1", now);
        UserGrowthDO gd = MarketingPersistenceConverter.toUserGrowthDO(growth);
        assertEquals(1L, gd.getUserId());

        Task task = TaskFactory.create("TK", "task", "DAILY", 3, "POINT", "10");
        TaskDO taskDO = MarketingPersistenceConverter.toTaskDO(task);
        assertEquals("TK", taskDO.getTaskCode());

        TaskRecord record = TaskFactory.startRecord(1L, 10L);
        TaskRecordDO trd = MarketingPersistenceConverter.toTaskRecordDO(record);
        assertEquals(TaskRecordStatus.IN_PROGRESS.name(), trd.getStatus());

        CheckInRecord checkIn = CheckInFactory.checkIn(1L, LocalDate.now(), 3);
        CheckInRecordDO cid = MarketingPersistenceConverter.toCheckInRecordDO(checkIn);
        assertEquals(3, cid.getContinuousDays());

        InviteRecord invite = InviteFactory.create(1L, "APP", now);
        InviteRecordDO iid = MarketingPersistenceConverter.toInviteRecordDO(invite);
        assertNotNull(iid.getInviteCode());

        PointAccount account = PointFactory.createAccount(1L);
        PointAccountDO pad = MarketingPersistenceConverter.toPointAccountDO(account);
        assertEquals(0L, pad.getAvailablePoints());

        PointRecord pointRecord = PointFactory.createRecord(1L, 1L, "EARN", 10, 10, "TASK", "1", "k1");
        PointRecordDO prd = MarketingPersistenceConverter.toPointRecordDO(pointRecord);
        assertEquals("EARN", prd.getChangeType());

        RewardRecord reward = RewardFactory.create(1L, "POINT", "TASK", "1", "{}", "rk1");
        RewardRecordDO rrd = MarketingPersistenceConverter.toRewardRecordDO(reward);
        assertEquals("POINT", rrd.getRewardType());

        MarketingStatistics stats = MarketingStatistics.of(StatisticsDimension.COUPON, "k", "claimed", 5L, LocalDate.now());
        MarketingStatisticsDO sd = MarketingPersistenceConverter.toStatisticsDO(stats);
        assertEquals("COUPON", sd.getStatDimension());

        MarketingOutboxEvent outbox = MarketingOutboxEvent.builder().eventId("e1").eventType("CouponClaimed")
                .routingKey("marketing.coupon.claimed").payload("{}").status(OutboxStatus.PENDING).retryCount(0).build();
        MarketingOutboxEventDO od = MarketingPersistenceConverter.toOutboxDO(outbox);
        assertEquals("e1", od.getEventId());
        assertEquals(OutboxStatus.PENDING, MarketingPersistenceConverter.toOutbox(od).getStatus());
    }
}
