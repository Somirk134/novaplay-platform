package com.novaplay.module.marketing.domain.factory;

import com.novaplay.module.marketing.domain.enums.RewardSource;
import com.novaplay.module.marketing.domain.enums.RewardType;
import com.novaplay.module.marketing.domain.model.RewardRecord;

public final class RewardFactory {

    private RewardFactory() {
    }

    public static RewardRecord create(Long userId, String rewardType, String rewardSource,
                                      String sourceId, String rewardPayload, String idempotentKey) {
        return RewardRecord.create(userId, RewardType.from(rewardType), RewardSource.from(rewardSource),
                sourceId, rewardPayload, idempotentKey);
    }
}
