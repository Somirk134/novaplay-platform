package com.novaplay.module.marketing.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.PointAccount;

public final class PointSpecification {

    private PointSpecification() {
    }

    public static void assertSufficient(PointAccount account, long requiredPoints) {
        if (account == null || account.getAvailablePoints() < requiredPoints) {
            throw new BusinessException(MarketingErrorCode.POINT_INSUFFICIENT);
        }
    }

    public static boolean hasSufficient(PointAccount account, long requiredPoints) {
        return account != null && account.getAvailablePoints() >= requiredPoints;
    }
}
