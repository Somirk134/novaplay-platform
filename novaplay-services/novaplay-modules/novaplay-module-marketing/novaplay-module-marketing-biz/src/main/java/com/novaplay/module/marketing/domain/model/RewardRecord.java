package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.RewardSource;
import com.novaplay.module.marketing.domain.enums.RewardStatus;
import com.novaplay.module.marketing.domain.enums.RewardType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RewardRecord {
    private Long id;
    private Long userId;
    private RewardType rewardType;
    private RewardSource rewardSource;
    private String sourceId;
    private String rewardPayload;
    private RewardStatus status;
    private String idempotentKey;

    public static RewardRecord create(Long userId, RewardType rewardType, RewardSource rewardSource,
                                      String sourceId, String rewardPayload, String idempotentKey) {
        return RewardRecord.builder()
                .userId(userId)
                .rewardType(rewardType)
                .rewardSource(rewardSource)
                .sourceId(sourceId)
                .rewardPayload(rewardPayload)
                .status(RewardStatus.PENDING)
                .idempotentKey(idempotentKey)
                .build();
    }

    public void markSuccess() {
        if (status == RewardStatus.SUCCESS) {
            return;
        }
        if (status == RewardStatus.FAILED) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = RewardStatus.SUCCESS;
    }

    public void markFailed() {
        if (status == RewardStatus.SUCCESS) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = RewardStatus.FAILED;
    }
}
