package com.novaplay.module.marketing.infrastructure.api;

import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.dto.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("standalone")
public class StandaloneMarketingApiImpl implements MarketingApi {
    @Override public Long createCouponTemplate(CreateCouponTemplateRequest request) { return 0L; }
    @Override public Long createCouponIssue(CreateCouponIssueRequest request) { return 0L; }
    @Override public ClaimCouponResponse claimCoupon(ClaimCouponRequest request) { return new ClaimCouponResponse(); }
    @Override public void lockCoupon(LockCouponRequest request) { }
    @Override public void unlockCoupon(UnlockCouponRequest request) { }
    @Override public RedeemCouponResponse redeemCoupon(RedeemCouponRequest request) { return new RedeemCouponResponse(); }
    @Override public Long grantMembership(GrantMembershipRequest request) { return 0L; }
    @Override public void cancelMembership(CancelMembershipRequest request) { }
    @Override public CheckInResponse recordCheckIn(CheckInRequest request) { return new CheckInResponse(); }
    @Override public Long recordInvite(RecordInviteRequest request) { return 0L; }
    @Override public void acceptInvite(AcceptInviteRequest request) { }
    @Override public TaskProgressDTO progressTask(ProgressTaskRequest request) { return new TaskProgressDTO(); }
    @Override public void completeTask(CompleteTaskRequest request) { }
    @Override public Long grantReward(GrantRewardRequest request) { return 0L; }
    @Override public void adjustGrowth(AdjustGrowthRequest request) { }
    @Override public void deductPoints(DeductPointsRequest request) { }
    @Override public void creditPoints(CreditPointsRequest request) { }
}
