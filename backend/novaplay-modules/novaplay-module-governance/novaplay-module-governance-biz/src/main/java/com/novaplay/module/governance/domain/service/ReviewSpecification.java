package com.novaplay.module.governance.domain.service;

import com.novaplay.module.governance.domain.enums.ReviewStatus;

import java.util.EnumSet;
import java.util.Set;

public final class ReviewSpecification {

    private static final Set<ReviewStatus> PUBLIC_STATUSES = EnumSet.of(ReviewStatus.APPROVED);
    private static final Set<ReviewStatus> MODIFIABLE_STATUSES = EnumSet.of(ReviewStatus.PENDING);

    private ReviewSpecification() {
    }

    public static boolean isPubliclyVisible(ReviewStatus status) {
        return PUBLIC_STATUSES.contains(status);
    }

    public static boolean isModifiable(ReviewStatus status) {
        return MODIFIABLE_STATUSES.contains(status);
    }

    public static boolean isOwnedByUser(Long reviewUserId, Long operatorUserId) {
        return reviewUserId != null && reviewUserId.equals(operatorUserId);
    }
}
