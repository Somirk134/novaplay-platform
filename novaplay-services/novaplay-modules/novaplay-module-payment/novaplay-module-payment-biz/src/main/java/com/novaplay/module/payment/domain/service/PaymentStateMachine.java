package com.novaplay.module.payment.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.PaymentStatus;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class PaymentStateMachine {

    private static final Map<PaymentStatus, Set<PaymentStatus>> TRANSITIONS = new EnumMap<>(PaymentStatus.class);

    static {
        TRANSITIONS.put(PaymentStatus.PENDING, EnumSet.of(PaymentStatus.SUCCESS, PaymentStatus.FAILED, PaymentStatus.CLOSED));
        TRANSITIONS.put(PaymentStatus.SUCCESS, EnumSet.noneOf(PaymentStatus.class));
        TRANSITIONS.put(PaymentStatus.FAILED, EnumSet.of(PaymentStatus.CLOSED));
        TRANSITIONS.put(PaymentStatus.CLOSED, EnumSet.noneOf(PaymentStatus.class));
    }

    private PaymentStateMachine() {
    }

    public static void assertTransition(PaymentStatus from, PaymentStatus to) {
        Set<PaymentStatus> allowed = TRANSITIONS.getOrDefault(from, EnumSet.noneOf(PaymentStatus.class));
        if (!allowed.contains(to)) {
            throw new BusinessException(PaymentErrorCode.INVALID_STATUS_TRANSITION);
        }
    }
}
