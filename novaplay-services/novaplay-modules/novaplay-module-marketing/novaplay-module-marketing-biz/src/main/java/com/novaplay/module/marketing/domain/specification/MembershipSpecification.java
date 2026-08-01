package com.novaplay.module.marketing.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.MembershipStatus;
import com.novaplay.module.marketing.domain.model.Membership;

import java.time.LocalDateTime;
import java.util.Optional;

public final class MembershipSpecification {

    private MembershipSpecification() {
    }

    public static void assertNoActiveMembership(Optional<Membership> existing) {
        if (existing.isPresent() && existing.get().getStatus() == MembershipStatus.ACTIVE) {
            throw new BusinessException(MarketingErrorCode.MEMBERSHIP_ALREADY_ACTIVE);
        }
    }

    public static boolean isActive(Membership membership, LocalDateTime now) {
        return membership != null && membership.isActive(now);
    }

    public static boolean canCancel(Membership membership) {
        return membership != null
                && (membership.getStatus() == MembershipStatus.ACTIVE
                || membership.getStatus() == MembershipStatus.PENDING);
    }
}
