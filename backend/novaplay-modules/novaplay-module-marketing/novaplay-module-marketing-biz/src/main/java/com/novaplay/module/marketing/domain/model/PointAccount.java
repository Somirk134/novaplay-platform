package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PointAccount {
    private Long id;
    private Long userId;
    private long availablePoints;
    private long frozenPoints;
    private long totalEarned;
    private long totalSpent;
    private String status;

    public static PointAccount create(Long userId) {
        return PointAccount.builder()
                .userId(userId)
                .availablePoints(0)
                .frozenPoints(0)
                .totalEarned(0)
                .totalSpent(0)
                .status("NORMAL")
                .build();
    }

    public void credit(long points) {
        assertNormal();
        if (points <= 0) {
            return;
        }
        availablePoints += points;
        totalEarned += points;
    }

    public void debit(long points) {
        assertNormal();
        if (points <= 0) {
            return;
        }
        if (availablePoints < points) {
            throw new BusinessException(MarketingErrorCode.POINT_INSUFFICIENT);
        }
        availablePoints -= points;
        totalSpent += points;
    }

    public void freeze(long points) {
        assertNormal();
        if (points <= 0) {
            return;
        }
        if (availablePoints < points) {
            throw new BusinessException(MarketingErrorCode.POINT_INSUFFICIENT);
        }
        availablePoints -= points;
        frozenPoints += points;
    }

    public void unfreeze(long points) {
        assertNormal();
        if (points <= 0) {
            return;
        }
        if (frozenPoints < points) {
            throw new BusinessException(MarketingErrorCode.POINT_INSUFFICIENT);
        }
        frozenPoints -= points;
        availablePoints += points;
    }

    public void freezeAccount() {
        status = "FROZEN";
    }

    public void unfreezeAccount() {
        status = "NORMAL";
    }

    private void assertNormal() {
        if (!"NORMAL".equals(status)) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
    }
}
