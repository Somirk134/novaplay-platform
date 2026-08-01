package com.novaplay.module.marketing.domain.factory;

import com.novaplay.module.marketing.domain.enums.PointChangeType;
import com.novaplay.module.marketing.domain.model.PointAccount;
import com.novaplay.module.marketing.domain.model.PointRecord;

public final class PointFactory {

    private PointFactory() {
    }

    public static PointAccount createAccount(Long userId) {
        return PointAccount.create(userId);
    }

    public static PointRecord createRecord(Long accountId, Long userId, String changeType, long points,
                                           long balanceAfter, String bizType, String bizId,
                                           String idempotentKey) {
        return PointRecord.record(accountId, userId, PointChangeType.from(changeType),
                points, balanceAfter, bizType, bizId, idempotentKey);
    }
}
