package com.novaplay.module.wallet.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;
import com.novaplay.module.wallet.domain.enums.WithdrawAuditStatus;
import com.novaplay.module.wallet.domain.enums.WithdrawStatus;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class WithdrawStateMachine {
    private static final Map<WithdrawStatus, Set<WithdrawStatus>> TRANSITIONS = new EnumMap<>(WithdrawStatus.class);
    private static final Map<WithdrawAuditStatus, Set<WithdrawAuditStatus>> AUDIT_TRANSITIONS = new EnumMap<>(WithdrawAuditStatus.class);

    static {
        TRANSITIONS.put(WithdrawStatus.PENDING, EnumSet.of(WithdrawStatus.PROCESSING, WithdrawStatus.CANCELLED, WithdrawStatus.FAILED));
        TRANSITIONS.put(WithdrawStatus.PROCESSING, EnumSet.of(WithdrawStatus.SUCCESS, WithdrawStatus.FAILED));
        TRANSITIONS.put(WithdrawStatus.SUCCESS, EnumSet.noneOf(WithdrawStatus.class));
        TRANSITIONS.put(WithdrawStatus.FAILED, EnumSet.noneOf(WithdrawStatus.class));
        TRANSITIONS.put(WithdrawStatus.CANCELLED, EnumSet.noneOf(WithdrawStatus.class));
        AUDIT_TRANSITIONS.put(WithdrawAuditStatus.PENDING, EnumSet.of(WithdrawAuditStatus.APPROVED, WithdrawAuditStatus.REJECTED));
        AUDIT_TRANSITIONS.put(WithdrawAuditStatus.APPROVED, EnumSet.noneOf(WithdrawAuditStatus.class));
        AUDIT_TRANSITIONS.put(WithdrawAuditStatus.REJECTED, EnumSet.noneOf(WithdrawAuditStatus.class));
    }

    private WithdrawStateMachine() {}

    public static void assertTransition(WithdrawStatus from, WithdrawStatus to) {
        if (!TRANSITIONS.getOrDefault(from, EnumSet.noneOf(WithdrawStatus.class)).contains(to)) {
            throw new BusinessException(WalletErrorCode.INVALID_STATUS_TRANSITION);
        }
    }

    public static void assertAuditTransition(WithdrawAuditStatus from, WithdrawAuditStatus to) {
        if (!AUDIT_TRANSITIONS.getOrDefault(from, EnumSet.noneOf(WithdrawAuditStatus.class)).contains(to)) {
            throw new BusinessException(WalletErrorCode.INVALID_STATUS_TRANSITION);
        }
    }
}
