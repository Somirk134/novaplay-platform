package com.novaplay.module.payment.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.RefundStatus;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class RefundStateMachine {

    private static final Map<RefundStatus, Set<RefundStatus>> TRANSITIONS = new EnumMap<>(RefundStatus.class);

    static {
        TRANSITIONS.put(RefundStatus.PENDING, EnumSet.of(RefundStatus.SUCCESS, RefundStatus.FAILED));
        TRANSITIONS.put(RefundStatus.SUCCESS, EnumSet.noneOf(RefundStatus.class));
        TRANSITIONS.put(RefundStatus.FAILED, EnumSet.noneOf(RefundStatus.class));
    }

    private RefundStateMachine() {
    }

    public static void assertTransition(RefundStatus from, RefundStatus to) {
        Set<RefundStatus> allowed = TRANSITIONS.getOrDefault(from, EnumSet.noneOf(RefundStatus.class));
        if (!allowed.contains(to)) {
            throw new BusinessException(PaymentErrorCode.INVALID_STATUS_TRANSITION);
        }
    }
}
