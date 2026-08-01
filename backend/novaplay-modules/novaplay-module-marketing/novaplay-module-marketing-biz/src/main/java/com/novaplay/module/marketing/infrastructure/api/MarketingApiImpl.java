package com.novaplay.module.marketing.infrastructure.api;

import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingApiImpl implements MarketingApi {
    private final MarketingApplicationService applicationService;

    @Override public Long createCouponTemplate(CreateCouponTemplateRequest request) { return applicationService.createCouponTemplate(request); }
    @Override public Long createCouponIssue(CreateCouponIssueRequest request) { return applicationService.createCouponIssue(request); }
    @Override public ClaimCouponResponse claimCoupon(ClaimCouponRequest request) { return applicationService.claimCoupon(request); }
    @Override public void lockCoupon(LockCouponRequest request) { applicationService.lockCoupon(request); }
    @Override public void unlockCoupon(UnlockCouponRequest request) { applicationService.unlockCoupon(request); }
    @Override public RedeemCouponResponse redeemCoupon(RedeemCouponRequest request) { return applicationService.redeemCoupon(request); }
    @Override public Long grantMembership(GrantMembershipRequest request) { return applicationService.grantMembership(request); }
    @Override public void cancelMembership(CancelMembershipRequest request) { applicationService.cancelMembership(request); }
    @Override public CheckInResponse recordCheckIn(CheckInRequest request) { return applicationService.recordCheckIn(request); }
    @Override public Long recordInvite(RecordInviteRequest request) { return applicationService.recordInvite(request); }
    @Override public void acceptInvite(AcceptInviteRequest request) { applicationService.acceptInvite(request); }
    @Override public TaskProgressDTO progressTask(ProgressTaskRequest request) { return applicationService.progressTask(request); }
    @Override public void completeTask(CompleteTaskRequest request) { applicationService.completeTask(request); }
    @Override public Long grantReward(GrantRewardRequest request) { return applicationService.grantReward(request); }
    @Override public void adjustGrowth(AdjustGrowthRequest request) { applicationService.adjustGrowth(request); }
    @Override public void deductPoints(DeductPointsRequest request) { applicationService.deductPoints(request); }
    @Override public void creditPoints(CreditPointsRequest request) { applicationService.creditPoints(request); }
}
