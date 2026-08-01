package com.novaplay.module.marketing.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;

public final class InviteSpecification {

    private InviteSpecification() {
    }

    public static void assertQuotaNotExceeded(long currentCount, long dailyLimit, long totalLimit) {
        if (dailyLimit > 0 && currentCount >= dailyLimit) {
            throw new BusinessException(MarketingErrorCode.INVITE_QUOTA_EXCEEDED);
        }
        if (totalLimit > 0 && currentCount >= totalLimit) {
            throw new BusinessException(MarketingErrorCode.INVITE_QUOTA_EXCEEDED);
        }
    }

    public static boolean withinDailyQuota(long currentCount, long dailyLimit) {
        return dailyLimit <= 0 || currentCount < dailyLimit;
    }
}
