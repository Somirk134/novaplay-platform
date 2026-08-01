package com.novaplay.module.marketing.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingApplicationService;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import com.novaplay.module.marketing.application.service.MarketingStatisticsApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiImplCoverageTest {

    @Mock private MarketingApplicationService marketingApplicationService;
    @Mock private MarketingQueryApplicationService queryApplicationService;
    @Mock private MarketingStatisticsApplicationService statisticsApplicationService;
    @InjectMocks private MarketingApiImpl marketingApi;
    private MarketingQueryApiImpl marketingQueryApi;
    private MarketingStatisticsApiImpl marketingStatisticsApi;

    @BeforeEach void init() {
        marketingQueryApi = new MarketingQueryApiImpl(queryApplicationService);
        marketingStatisticsApi = new MarketingStatisticsApiImpl(statisticsApplicationService);
    }

    @Test void marketingApiDelegates() {
        when(marketingApplicationService.createCouponTemplate(any())).thenReturn(1L);
        when(marketingApplicationService.createCouponIssue(any())).thenReturn(2L);
        when(marketingApplicationService.claimCoupon(any())).thenReturn(new ClaimCouponResponse());
        when(marketingApplicationService.redeemCoupon(any())).thenReturn(new RedeemCouponResponse());
        when(marketingApplicationService.grantMembership(any())).thenReturn(3L);
        when(marketingApplicationService.recordCheckIn(any())).thenReturn(new CheckInResponse());
        when(marketingApplicationService.recordInvite(any())).thenReturn(4L);
        when(marketingApplicationService.progressTask(any())).thenReturn(new TaskProgressDTO());
        when(marketingApplicationService.grantReward(any())).thenReturn(5L);

        assertEquals(1L, marketingApi.createCouponTemplate(new CreateCouponTemplateRequest()));
        assertEquals(2L, marketingApi.createCouponIssue(new CreateCouponIssueRequest()));
        assertNotNull(marketingApi.claimCoupon(new ClaimCouponRequest()));
        marketingApi.lockCoupon(new LockCouponRequest());
        marketingApi.unlockCoupon(new UnlockCouponRequest());
        assertNotNull(marketingApi.redeemCoupon(new RedeemCouponRequest()));
        assertEquals(3L, marketingApi.grantMembership(new GrantMembershipRequest()));
        marketingApi.cancelMembership(new CancelMembershipRequest());
        assertNotNull(marketingApi.recordCheckIn(new CheckInRequest()));
        assertEquals(4L, marketingApi.recordInvite(new RecordInviteRequest()));
        marketingApi.acceptInvite(new AcceptInviteRequest());
        assertNotNull(marketingApi.progressTask(new ProgressTaskRequest()));
        marketingApi.completeTask(new CompleteTaskRequest());
        assertEquals(5L, marketingApi.grantReward(new GrantRewardRequest()));
        marketingApi.adjustGrowth(new AdjustGrowthRequest());
        marketingApi.deductPoints(new DeductPointsRequest());
        marketingApi.creditPoints(new CreditPointsRequest());
    }

    @Test void queryApiDelegates() {
        when(queryApplicationService.listUserCouponsForApi(any())).thenReturn(List.of());
        when(queryApplicationService.getCouponTemplate(any())).thenReturn(new CouponTemplateDTO());
        when(queryApplicationService.getCouponIssue(any())).thenReturn(new CouponIssueDTO());
        when(queryApplicationService.previewCouponDiscount(any())).thenReturn(new DiscountPreviewDTO());
        when(queryApplicationService.getUserMembership(any())).thenReturn(new MembershipDTO());
        when(queryApplicationService.listMembershipLevels()).thenReturn(List.of());
        when(queryApplicationService.listGrowthLevels()).thenReturn(List.of());
        when(queryApplicationService.getUserGrowth(any())).thenReturn(new UserGrowthDTO());
        when(queryApplicationService.listTasksForApi(any())).thenReturn(List.of());
        when(queryApplicationService.listUserTaskRecordsForApi(any())).thenReturn(List.of());
        when(queryApplicationService.getCheckInStatus(any())).thenReturn(new CheckInStatusDTO());
        when(queryApplicationService.listInviteRecords(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.getPointAccount(any())).thenReturn(new PointAccountDTO());
        when(queryApplicationService.listPointRecords(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));

        assertNotNull(marketingQueryApi.listUserCoupons(new ListUserCouponsQuery()));
        assertNotNull(marketingQueryApi.getCouponTemplate(new GetCouponTemplateQuery()));
        assertNotNull(marketingQueryApi.getCouponIssue(new GetCouponIssueQuery()));
        assertNotNull(marketingQueryApi.previewCouponDiscount(new PreviewCouponDiscountQuery()));
        assertNotNull(marketingQueryApi.getUserMembership(new GetUserMembershipQuery()));
        assertNotNull(marketingQueryApi.listMembershipLevels());
        assertNotNull(marketingQueryApi.listGrowthLevels());
        assertNotNull(marketingQueryApi.getUserGrowth(new GetUserGrowthQuery()));
        assertNotNull(marketingQueryApi.listTasks(new ListTasksQuery()));
        assertNotNull(marketingQueryApi.listUserTaskRecords(new ListUserTaskRecordsQuery()));
        assertNotNull(marketingQueryApi.getCheckInStatus(new GetCheckInStatusQuery()));
        assertNotNull(marketingQueryApi.listInviteRecords(new ListInviteRecordsQuery()));
        assertNotNull(marketingQueryApi.getPointAccount(new GetPointAccountQuery()));
        assertNotNull(marketingQueryApi.listPointRecords(new ListPointRecordsQuery()));
    }

    @Test void statisticsApiDelegates() {
        when(statisticsApplicationService.getCouponStatistics(any())).thenReturn(new CouponStatisticsDTO());
        when(statisticsApplicationService.getMembershipStatistics(any())).thenReturn(new MembershipStatisticsDTO());
        when(statisticsApplicationService.getTaskStatistics(any())).thenReturn(new TaskStatisticsDTO());
        when(statisticsApplicationService.getMarketingOverview(any())).thenReturn(new MarketingOverviewDTO());

        assertNotNull(marketingStatisticsApi.getCouponStatistics(new GetCouponStatisticsQuery()));
        assertNotNull(marketingStatisticsApi.getMembershipStatistics(new GetMembershipStatisticsQuery()));
        assertNotNull(marketingStatisticsApi.getTaskStatistics(new GetTaskStatisticsQuery()));
        assertNotNull(marketingStatisticsApi.getMarketingOverview(new GetMarketingOverviewQuery()));
    }
}
