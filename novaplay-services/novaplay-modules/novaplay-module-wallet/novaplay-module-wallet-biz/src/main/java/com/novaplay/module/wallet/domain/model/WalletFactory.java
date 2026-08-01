package com.novaplay.module.wallet.domain.model;

import com.novaplay.module.wallet.domain.enums.*;
import com.novaplay.module.wallet.domain.model.vo.RechargeNo;
import com.novaplay.module.wallet.domain.model.vo.WithdrawNo;
import java.time.LocalDateTime;

public final class WalletFactory {
    private WalletFactory() {}

    public static Wallet create(Long ownerId, OwnerType ownerType, LocalDateTime now) {
        return Wallet.builder()
                .ownerId(ownerId)
                .ownerType(ownerType)
                .availableAmount(0L)
                .frozenAmount(0L)
                .totalRecharge(0L)
                .totalIncome(0L)
                .totalWithdraw(0L)
                .status(WalletStatus.NORMAL)
                .createdAt(now)
                .build();
    }

    public static WalletFreezeRecord createFreeze(Long accountId, long amount, FreezeType freezeType, Long bizId, LocalDateTime now) {
        return WalletFreezeRecord.builder()
                .accountId(accountId)
                .amount(amount)
                .freezeType(freezeType)
                .bizId(bizId)
                .status(FreezeStatus.FROZEN)
                .createdAt(now)
                .build();
    }

    public static WalletEscrow createEscrow(Long orderId, Long userId, long amount, LocalDateTime now) {
        return WalletEscrow.builder()
                .orderId(orderId)
                .userId(userId)
                .escrowAmount(amount)
                .status(EscrowStatus.ESCROWED)
                .createdAt(now)
                .build();
    }

    public static WalletRecharge createRecharge(RechargeNo rechargeNo, Long accountId, long amount, String payChannel, LocalDateTime now) {
        return WalletRecharge.builder()
                .rechargeNo(rechargeNo)
                .accountId(accountId)
                .amount(amount)
                .payChannel(payChannel)
                .status(RechargeStatus.PENDING)
                .createdAt(now)
                .build();
    }

    public static WalletWithdraw createWithdraw(WithdrawNo withdrawNo, Long accountId, long amount, long fee,
                                                Long bankAccountId, LocalDateTime now) {
        return WalletWithdraw.builder()
                .withdrawNo(withdrawNo)
                .accountId(accountId)
                .amount(amount)
                .fee(fee)
                .bankAccountId(bankAccountId)
                .status(WithdrawStatus.PENDING)
                .auditStatus(WithdrawAuditStatus.PENDING)
                .createdAt(now)
                .build();
    }
}
