package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingApplicationService {
    private final CouponApplicationService couponApplicationService;
    private final MembershipApplicationService membershipApplicationService;
    private final TaskApplicationService taskApplicationService;
    private final CheckInApplicationService checkInApplicationService;
    private final InviteApplicationService inviteApplicationService;
    private final PointApplicationService pointApplicationService;
    private final RewardApplicationService rewardApplicationService;
    private final GrowthApplicationService growthApplicationService;

    public Long createCouponTemplate(CreateCouponTemplateRequest request) {
        return couponApplicationService.createTemplate(request);
    }

    public Long createCouponIssue(CreateCouponIssueRequest request) {
        return couponApplicationService.createIssue(request);
    }

    public ClaimCouponResponse claimCoupon(ClaimCouponRequest request) {
        return couponApplicationService.claim(request);
    }

    public void lockCoupon(LockCouponRequest request) {
        couponApplicationService.lock(request);
    }

    public void unlockCoupon(UnlockCouponRequest request) {
        couponApplicationService.unlock(request);
    }

    public RedeemCouponResponse redeemCoupon(RedeemCouponRequest request) {
        return couponApplicationService.redeem(request);
    }

    public Long grantMembership(GrantMembershipRequest request) {
        return membershipApplicationService.grant(request);
    }

    public void cancelMembership(CancelMembershipRequest request) {
        membershipApplicationService.cancel(request);
    }

    public CheckInResponse recordCheckIn(CheckInRequest request) {
        return checkInApplicationService.recordCheckIn(request);
    }

    public Long recordInvite(RecordInviteRequest request) {
        return inviteApplicationService.record(request);
    }

    public void acceptInvite(AcceptInviteRequest request) {
        inviteApplicationService.accept(request);
    }

    public TaskProgressDTO progressTask(ProgressTaskRequest request) {
        return taskApplicationService.progress(request);
    }

    public void completeTask(CompleteTaskRequest request) {
        taskApplicationService.complete(request);
    }

    public Long grantReward(GrantRewardRequest request) {
        return rewardApplicationService.grant(request);
    }

    public void adjustGrowth(AdjustGrowthRequest request) {
        growthApplicationService.adjustGrowth(request);
    }

    public void deductPoints(DeductPointsRequest request) {
        pointApplicationService.deduct(request);
    }

    public void creditPoints(CreditPointsRequest request) {
        pointApplicationService.credit(request);
    }
}
