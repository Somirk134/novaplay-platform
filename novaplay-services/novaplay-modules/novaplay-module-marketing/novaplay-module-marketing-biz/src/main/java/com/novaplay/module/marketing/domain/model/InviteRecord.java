package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.InviteStatus;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.RewardStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class InviteRecord {
    private Long id;
    private Long inviterId;
    private Long inviteeId;
    private String inviteCode;
    private String channel;
    private InviteStatus status;
    private LocalDateTime invitedAt;
    private LocalDateTime acceptedAt;
    private RewardStatus rewardStatus;

    public static InviteRecord create(Long inviterId, String inviteCode, String channel, LocalDateTime invitedAt) {
        return InviteRecord.builder()
                .inviterId(inviterId)
                .inviteCode(inviteCode)
                .channel(channel)
                .status(InviteStatus.PENDING)
                .invitedAt(invitedAt)
                .rewardStatus(RewardStatus.PENDING)
                .build();
    }

    public void accept(Long inviteeId, LocalDateTime now) {
        if (status != InviteStatus.PENDING) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        this.inviteeId = inviteeId;
        status = InviteStatus.SUCCESS;
        acceptedAt = now;
    }

    public void expire(LocalDateTime now) {
        if (status == InviteStatus.SUCCESS) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = InviteStatus.EXPIRED;
    }

    public void markRewardGranted() {
        rewardStatus = RewardStatus.SUCCESS;
    }

    public void markRewardFailed() {
        rewardStatus = RewardStatus.FAILED;
    }

    public boolean isSuccessful() {
        return status == InviteStatus.SUCCESS;
    }
}
