package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.factory.RewardFactory;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.*;
import com.novaplay.module.marketing.domain.service.GrowthDomainService;
import com.novaplay.module.marketing.domain.service.RewardDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemainingApplicationServicesCoverageTest {
    @Mock UserGrowthRepository userGrowthRepository;
    @Mock GrowthLevelRepository growthLevelRepository;
    @Mock RewardRecordRepository rewardRecordRepository;
    @Mock MarketingCacheGateway cacheGateway;
    @Mock OutboxRepository outboxRepository;
    @Mock PointApplicationService pointApplicationService;
    @Mock MembershipApplicationService membershipApplicationService;
    @Mock CouponApplicationService couponApplicationService;

    @Mock TaskApplicationService taskApplicationService;
    @Mock CheckInApplicationService checkInApplicationService;
    @Mock InviteApplicationService inviteApplicationService;
    @Mock RewardApplicationService rewardApplicationService;
    @Mock GrowthApplicationService growthApplicationService;

    @Mock MarketingStatisticsRepository statisticsRepository;

    GrowthDomainService growthDomainService;
    RewardDomainService rewardDomainService;
    OutboxApplicationService outboxService;
    GrowthApplicationService growthService;
    RewardApplicationService rewardService;
    MarketingApplicationService marketingStub;
    MarketingStatisticsApplicationService statisticsStub;

    @BeforeEach void setUp() {
        growthDomainService = new GrowthDomainService(growthLevelRepository, userGrowthRepository);
        rewardDomainService = new RewardDomainService(rewardRecordRepository);
        outboxService = new OutboxApplicationService(outboxRepository);
        lenient().when(outboxRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        growthService = new GrowthApplicationService(userGrowthRepository, growthLevelRepository,
                growthDomainService, cacheGateway, outboxService);
        rewardService = new RewardApplicationService(rewardRecordRepository, rewardDomainService,
                pointApplicationService, growthService, membershipApplicationService, couponApplicationService);
        marketingStub = new MarketingApplicationService(couponApplicationService, membershipApplicationService,
                taskApplicationService, checkInApplicationService, inviteApplicationService,
                pointApplicationService, rewardApplicationService, growthApplicationService);
        statisticsStub = new MarketingStatisticsApplicationService(statisticsRepository, cacheGateway);
        lenient().when(statisticsRepository.findByKey(any(), anyString(), anyString(), any())).thenReturn(Optional.empty());
        lenient().when(statisticsRepository.findByDimension(any(), any())).thenReturn(List.of());
    }

    @Test void growthAdjust() {
        GrowthLevel level = GrowthLevel.create("L1", "Level 1", 0, GrowthOwnerType.USER);
        when(growthLevelRepository.findByOwnerType(GrowthOwnerType.USER)).thenReturn(List.of(level));
        when(userGrowthRepository.findByUserId(1L, GrowthOwnerType.USER)).thenReturn(Optional.empty());
        when(userGrowthRepository.save(any())).thenAnswer(inv -> {
            UserGrowth g = inv.getArgument(0);
            return UserGrowth.builder().id(1L).userId(g.getUserId()).ownerType(g.getOwnerType())
                    .growthValue(g.getGrowthValue()).levelCode(g.getLevelCode()).updatedAt(g.getUpdatedAt()).build();
        });
        AdjustGrowthRequest req = new AdjustGrowthRequest();
        req.setUserId(1L);
        req.setDelta(10);
        growthService.adjustGrowth(req);
        verify(cacheGateway).evictUserGrowth(1L);
    }

    @Test void rewardGrantPointGrowthMembershipCoupon() {
        when(rewardRecordRepository.findByIdempotentKey(anyString())).thenReturn(Optional.empty());
        when(rewardRecordRepository.save(any())).thenAnswer(inv -> {
            RewardRecord r = inv.getArgument(0);
            return RewardRecord.builder().id(1L).userId(r.getUserId()).rewardType(r.getRewardType())
                    .rewardSource(r.getRewardSource()).sourceId(r.getSourceId())
                    .rewardPayload(r.getRewardPayload()).status(r.getStatus())
                    .idempotentKey(r.getIdempotentKey()).build();
        });

        GrantRewardRequest pointReq = new GrantRewardRequest();
        pointReq.setUserId(1L);
        pointReq.setRewardType("POINT");
        pointReq.setRewardSource("TASK");
        pointReq.setSourceId("1");
        pointReq.setIdempotentKey("rk1");
        pointReq.setRewardPayload(Map.of("points", 10L));
        assertEquals(1L, rewardService.grant(pointReq));

        GrantRewardRequest growthReq = new GrantRewardRequest();
        growthReq.setUserId(1L);
        growthReq.setRewardType("GROWTH");
        growthReq.setRewardSource("TASK");
        growthReq.setSourceId("2");
        growthReq.setIdempotentKey("rk2");
        growthReq.setRewardPayload(Map.of("delta", 5));
        when(growthLevelRepository.findByOwnerType(GrowthOwnerType.USER)).thenReturn(List.of(
                GrowthLevel.create("L1", "L1", 0, GrowthOwnerType.USER)));
        when(userGrowthRepository.findByUserId(1L, GrowthOwnerType.USER)).thenReturn(Optional.empty());
        when(userGrowthRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(1L, rewardService.grant(growthReq));

        GrantRewardRequest membershipReq = new GrantRewardRequest();
        membershipReq.setUserId(1L);
        membershipReq.setRewardType("MEMBERSHIP");
        membershipReq.setRewardSource("CAMPAIGN");
        membershipReq.setSourceId("3");
        membershipReq.setIdempotentKey("rk3");
        membershipReq.setRewardPayload(Map.of("levelCode", "GOLD"));
        when(membershipApplicationService.grant(any())).thenReturn(10L);
        assertEquals(1L, rewardService.grant(membershipReq));

        GrantRewardRequest couponReq = new GrantRewardRequest();
        couponReq.setUserId(1L);
        couponReq.setRewardType("COUPON");
        couponReq.setRewardSource("CAMPAIGN");
        couponReq.setSourceId("4");
        couponReq.setIdempotentKey("rk4");
        couponReq.setRewardPayload(Map.of("issueId", 100L));
        when(couponApplicationService.claim(any())).thenReturn(new ClaimCouponResponse());
        assertEquals(1L, rewardService.grant(couponReq));

        GrantRewardRequest taskReq = new GrantRewardRequest();
        taskReq.setUserId(1L);
        taskReq.setRewardType("TASK");
        taskReq.setRewardSource("TASK");
        taskReq.setSourceId("5");
        taskReq.setIdempotentKey("rk5");
        assertEquals(1L, rewardService.grant(taskReq));
    }

    @Test void marketingApplicationServiceDelegates() {
        when(couponApplicationService.createTemplate(any())).thenReturn(1L);
        when(couponApplicationService.createIssue(any())).thenReturn(2L);
        when(couponApplicationService.claim(any())).thenReturn(new ClaimCouponResponse());
        when(couponApplicationService.redeem(any())).thenReturn(new RedeemCouponResponse());
        when(membershipApplicationService.grant(any())).thenReturn(3L);
        when(checkInApplicationService.recordCheckIn(any())).thenReturn(new CheckInResponse());
        when(inviteApplicationService.record(any())).thenReturn(4L);
        when(taskApplicationService.progress(any())).thenReturn(new TaskProgressDTO());
        when(rewardApplicationService.grant(any())).thenReturn(5L);

        assertEquals(1L, marketingStub.createCouponTemplate(new CreateCouponTemplateRequest()));
        assertEquals(2L, marketingStub.createCouponIssue(new CreateCouponIssueRequest()));
        assertNotNull(marketingStub.claimCoupon(new ClaimCouponRequest()));
        marketingStub.lockCoupon(new LockCouponRequest());
        marketingStub.unlockCoupon(new UnlockCouponRequest());
        assertNotNull(marketingStub.redeemCoupon(new RedeemCouponRequest()));
        assertEquals(3L, marketingStub.grantMembership(new GrantMembershipRequest()));
        marketingStub.cancelMembership(new CancelMembershipRequest());
        assertNotNull(marketingStub.recordCheckIn(new CheckInRequest()));
        assertEquals(4L, marketingStub.recordInvite(new RecordInviteRequest()));
        marketingStub.acceptInvite(new AcceptInviteRequest());
        assertNotNull(marketingStub.progressTask(new ProgressTaskRequest()));
        marketingStub.completeTask(new CompleteTaskRequest());
        assertEquals(5L, marketingStub.grantReward(new GrantRewardRequest()));
        marketingStub.adjustGrowth(new AdjustGrowthRequest());
        marketingStub.deductPoints(new DeductPointsRequest());
        marketingStub.creditPoints(new CreditPointsRequest());

        assertNotNull(statisticsStub.getCouponStatistics(new GetCouponStatisticsQuery()));
        assertNotNull(statisticsStub.getMembershipStatistics(new GetMembershipStatisticsQuery()));
        assertNotNull(statisticsStub.getTaskStatistics(new GetTaskStatisticsQuery()));
        assertNotNull(statisticsStub.getMarketingOverview(new GetMarketingOverviewQuery()));
    }
}
