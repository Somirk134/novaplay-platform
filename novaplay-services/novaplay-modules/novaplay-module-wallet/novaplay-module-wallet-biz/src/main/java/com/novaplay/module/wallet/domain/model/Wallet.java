package com.novaplay.module.wallet.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.novaplay.module.wallet.domain.enums.TxDirection;
import com.novaplay.module.wallet.domain.enums.TxType;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;
import com.novaplay.module.wallet.domain.enums.WalletStatus;
import com.novaplay.module.wallet.domain.model.vo.TxNo;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Wallet {
    private Long id;
    private Long ownerId;
    private OwnerType ownerType;
    private long availableAmount;
    private long frozenAmount;
    private long totalRecharge;
    private long totalIncome;
    private long totalWithdraw;
    private WalletStatus status;
    private Long version;
    private LocalDateTime createdAt;

    public WalletTransaction credit(TxNo txNo, TxType txType, long amount, String bizType, Long bizId, String bizNo, LocalDateTime now) {
        assertActive();
        assertPositive(amount);
        long before = availableAmount;
        availableAmount += amount;
        if (txType == TxType.RECHARGE) {
            totalRecharge += amount;
        } else if (txType == TxType.SETTLEMENT || txType == TxType.REFUND) {
            totalIncome += amount;
        }
        return buildTx(txNo, txType, TxDirection.IN, amount, before, availableAmount, bizType, bizId, bizNo, now);
    }

    public WalletTransaction debit(TxNo txNo, TxType txType, long amount, String bizType, Long bizId, String bizNo, LocalDateTime now) {
        assertActive();
        assertPositive(amount);
        if (availableAmount < amount) {
            throw new BusinessException(WalletErrorCode.INSUFFICIENT_BALANCE);
        }
        long before = availableAmount;
        availableAmount -= amount;
        if (txType == TxType.WITHDRAW) {
            totalWithdraw += amount;
        }
        return buildTx(txNo, txType, TxDirection.OUT, amount, before, availableAmount, bizType, bizId, bizNo, now);
    }

    public void freeze(long amount) {
        assertActive();
        assertPositive(amount);
        if (availableAmount < amount) {
            throw new BusinessException(WalletErrorCode.INSUFFICIENT_BALANCE);
        }
        availableAmount -= amount;
        frozenAmount += amount;
    }

    public void unfreeze(long amount) {
        assertActive();
        assertPositive(amount);
        if (frozenAmount < amount) {
            throw new BusinessException(WalletErrorCode.INSUFFICIENT_FROZEN);
        }
        frozenAmount -= amount;
        availableAmount += amount;
    }

    public WalletTransaction consumeFrozen(TxNo txNo, long amount, String bizType, Long bizId, String bizNo, LocalDateTime now) {
        assertActive();
        assertPositive(amount);
        if (frozenAmount < amount) {
            throw new BusinessException(WalletErrorCode.INSUFFICIENT_FROZEN);
        }
        long before = availableAmount;
        frozenAmount -= amount;
        return buildTx(txNo, TxType.PAY, TxDirection.OUT, amount, before, availableAmount, bizType, bizId, bizNo, now);
    }

    public void freezeAccount() {
        if (status == WalletStatus.CLOSED) {
            throw new BusinessException(WalletErrorCode.INVALID_WALLET_STATUS);
        }
        status = WalletStatus.FROZEN;
    }

    public void enable() {
        if (status == WalletStatus.CLOSED) {
            throw new BusinessException(WalletErrorCode.INVALID_WALLET_STATUS);
        }
        status = WalletStatus.NORMAL;
    }

    public void close() {
        status = WalletStatus.CLOSED;
    }

    private WalletTransaction buildTx(TxNo txNo, TxType txType, TxDirection direction, long amount,
                                      long before, long after, String bizType, Long bizId, String bizNo, LocalDateTime now) {
        return WalletTransaction.builder()
                .txNo(txNo)
                .accountId(id)
                .txType(txType)
                .direction(direction)
                .amount(amount)
                .balanceBefore(before)
                .balanceAfter(after)
                .bizType(bizType)
                .bizId(bizId)
                .bizNo(bizNo)
                .createdAt(now)
                .build();
    }

    private void assertActive() {
        if (status != WalletStatus.NORMAL) {
            throw new BusinessException(WalletErrorCode.INVALID_WALLET_STATUS);
        }
    }

    private void assertPositive(long amount) {
        if (amount <= 0) {
            throw new BusinessException(WalletErrorCode.AMOUNT_INVALID);
        }
    }
}
