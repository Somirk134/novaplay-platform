package com.novaplay.module.marketing.api;

import com.novaplay.module.marketing.api.dto.*;

public interface MarketingApi {
    Long createCouponTemplate(CreateCouponTemplateRequest request);
    Long createCouponIssue(CreateCouponIssueRequest request);
    ClaimCouponResponse claimCoupon(ClaimCouponRequest request);
    void lockCoupon(LockCouponRequest request);
    void unlockCoupon(UnlockCouponRequest request);
    RedeemCouponResponse redeemCoupon(RedeemCouponRequest request);
    Long grantMembership(GrantMembershipRequest request);
    void cancelMembership(CancelMembershipRequest request);
    CheckInResponse recordCheckIn(CheckInRequest request);
    Long recordInvite(RecordInviteRequest request);
    void acceptInvite(AcceptInviteRequest request);
    TaskProgressDTO progressTask(ProgressTaskRequest request);
    void completeTask(CompleteTaskRequest request);
    Long grantReward(GrantRewardRequest request);
    void adjustGrowth(AdjustGrowthRequest request);
    void deductPoints(DeductPointsRequest request);
    void creditPoints(CreditPointsRequest request);
}
