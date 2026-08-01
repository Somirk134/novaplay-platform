package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.MembershipStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Membership {
    private Long id;
    private Long userId;
    private String levelCode;
    private MembershipStatus status;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private boolean autoRenew;
    private String privilegesSnapshot;
    private String sourceOrderNo;

    public static Membership createPending(Long userId, String levelCode, LocalDateTime startAt,
                                           LocalDateTime endAt, String sourceOrderNo) {
        return Membership.builder()
                .userId(userId)
                .levelCode(levelCode)
                .status(MembershipStatus.PENDING)
                .startAt(startAt)
                .endAt(endAt)
                .autoRenew(false)
                .sourceOrderNo(sourceOrderNo)
                .build();
    }

    public void activate(LocalDateTime now) {
        if (status == MembershipStatus.CANCELLED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = MembershipStatus.ACTIVE;
        if (startAt == null || startAt.isAfter(now)) {
            startAt = now;
        }
    }

    public void expire(LocalDateTime now) {
        if (status != MembershipStatus.ACTIVE && status != MembershipStatus.PENDING) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = MembershipStatus.EXPIRED;
        if (endAt == null || endAt.isAfter(now)) {
            endAt = now;
        }
    }

    public void cancel() {
        if (status == MembershipStatus.EXPIRED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = MembershipStatus.CANCELLED;
        autoRenew = false;
    }

    public void enableAutoRenew() {
        if (status != MembershipStatus.ACTIVE) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        autoRenew = true;
    }

    public void disableAutoRenew() {
        autoRenew = false;
    }

    public void renew(LocalDateTime newEndAt, String privilegesSnapshot) {
        if (status != MembershipStatus.ACTIVE) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        endAt = newEndAt;
        if (privilegesSnapshot != null) {
            this.privilegesSnapshot = privilegesSnapshot;
        }
    }

    public boolean isActive(LocalDateTime now) {
        return status == MembershipStatus.ACTIVE
                && startAt != null && !now.isBefore(startAt)
                && endAt != null && !now.isAfter(endAt);
    }
}
