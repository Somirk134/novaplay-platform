package com.novaplay.module.wallet.infrastructure.converter;

import com.novaplay.module.wallet.domain.enums.*;
import com.novaplay.module.wallet.domain.model.*;
import com.novaplay.module.wallet.domain.model.vo.RechargeNo;
import com.novaplay.module.wallet.domain.model.vo.TxNo;
import com.novaplay.module.wallet.domain.model.vo.WithdrawNo;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.*;

public final class WalletPersistenceConverter {
    private WalletPersistenceConverter() {}

    public static Wallet toWalletDomain(WalletAccountDO d) {
        return Wallet.builder()
                .id(d.getId())
                .ownerId(d.getOwnerId())
                .ownerType(OwnerType.valueOf(d.getOwnerType()))
                .availableAmount(d.getAvailableAmount() == null ? 0L : d.getAvailableAmount())
                .frozenAmount(d.getFrozenAmount() == null ? 0L : d.getFrozenAmount())
                .totalRecharge(d.getTotalRecharge() == null ? 0L : d.getTotalRecharge())
                .totalIncome(d.getTotalIncome() == null ? 0L : d.getTotalIncome())
                .totalWithdraw(d.getTotalWithdraw() == null ? 0L : d.getTotalWithdraw())
                .status(WalletStatus.valueOf(d.getStatus()))
                .version(d.getVersion())
                .createdAt(d.getCreateTime())
                .build();
    }

    public static WalletAccountDO toWalletDO(Wallet wallet) {
        WalletAccountDO d = new WalletAccountDO();
        d.setId(wallet.getId());
        d.setOwnerId(wallet.getOwnerId());
        d.setOwnerType(wallet.getOwnerType().name());
        d.setAvailableAmount(wallet.getAvailableAmount());
        d.setFrozenAmount(wallet.getFrozenAmount());
        d.setTotalRecharge(wallet.getTotalRecharge());
        d.setTotalIncome(wallet.getTotalIncome());
        d.setTotalWithdraw(wallet.getTotalWithdraw());
        d.setStatus(wallet.getStatus().name());
        d.setVersion(wallet.getVersion());
        return d;
    }

    public static WalletTransaction toTransactionDomain(WalletTransactionDO d) {
        return WalletTransaction.builder()
                .id(d.getId())
                .txNo(TxNo.of(d.getTxNo()))
                .accountId(d.getAccountId())
                .txType(TxType.valueOf(d.getTxType()))
                .direction(TxDirection.valueOf(d.getDirection()))
                .amount(d.getAmount() == null ? 0L : d.getAmount())
                .balanceBefore(d.getBalanceBefore() == null ? 0L : d.getBalanceBefore())
                .balanceAfter(d.getBalanceAfter() == null ? 0L : d.getBalanceAfter())
                .bizType(d.getBizType())
                .bizId(d.getBizId())
                .bizNo(d.getBizNo())
                .createdAt(d.getCreateTime())
                .build();
    }

    public static WalletTransactionDO toTransactionDO(WalletTransaction tx) {
        WalletTransactionDO d = new WalletTransactionDO();
        d.setId(tx.getId());
        d.setTxNo(tx.getTxNo().value());
        d.setAccountId(tx.getAccountId());
        d.setTxType(tx.getTxType().name());
        d.setDirection(tx.getDirection().name());
        d.setAmount(tx.getAmount());
        d.setBalanceBefore(tx.getBalanceBefore());
        d.setBalanceAfter(tx.getBalanceAfter());
        d.setBizType(tx.getBizType());
        d.setBizId(tx.getBizId());
        d.setBizNo(tx.getBizNo());
        return d;
    }

    public static WalletFreezeRecord toFreezeDomain(WalletFreezeRecordDO d) {
        return WalletFreezeRecord.builder()
                .id(d.getId())
                .accountId(d.getAccountId())
                .amount(d.getAmount() == null ? 0L : d.getAmount())
                .freezeType(FreezeType.valueOf(d.getFreezeType()))
                .bizId(d.getBizId())
                .status(FreezeStatus.valueOf(d.getStatus()))
                .createdAt(d.getCreateTime())
                .build();
    }

    public static WalletFreezeRecordDO toFreezeDO(WalletFreezeRecord record) {
        WalletFreezeRecordDO d = new WalletFreezeRecordDO();
        d.setId(record.getId());
        d.setAccountId(record.getAccountId());
        d.setAmount(record.getAmount());
        d.setFreezeType(record.getFreezeType().name());
        d.setBizId(record.getBizId());
        d.setStatus(record.getStatus().name());
        return d;
    }

    public static WalletEscrow toEscrowDomain(WalletEscrowDO d) {
        return WalletEscrow.builder()
                .id(d.getId())
                .orderId(d.getOrderId())
                .userId(d.getUserId())
                .escrowAmount(d.getEscrowAmount() == null ? 0L : d.getEscrowAmount())
                .status(EscrowStatus.valueOf(d.getStatus()))
                .settledAt(d.getSettledAt())
                .createdAt(d.getCreateTime())
                .build();
    }

    public static WalletEscrowDO toEscrowDO(WalletEscrow escrow) {
        WalletEscrowDO d = new WalletEscrowDO();
        d.setId(escrow.getId());
        d.setOrderId(escrow.getOrderId());
        d.setUserId(escrow.getUserId());
        d.setEscrowAmount(escrow.getEscrowAmount());
        d.setStatus(escrow.getStatus().name());
        d.setSettledAt(escrow.getSettledAt());
        return d;
    }

    public static WalletRecharge toRechargeDomain(WalletRechargeDO d) {
        return WalletRecharge.builder()
                .id(d.getId())
                .rechargeNo(RechargeNo.of(d.getRechargeNo()))
                .accountId(d.getAccountId())
                .amount(d.getAmount() == null ? 0L : d.getAmount())
                .payChannel(d.getPayChannel())
                .status(RechargeStatus.valueOf(d.getStatus()))
                .createdAt(d.getCreateTime())
                .build();
    }

    public static WalletRechargeDO toRechargeDO(WalletRecharge recharge) {
        WalletRechargeDO d = new WalletRechargeDO();
        d.setId(recharge.getId());
        d.setRechargeNo(recharge.getRechargeNo().value());
        d.setAccountId(recharge.getAccountId());
        d.setAmount(recharge.getAmount());
        d.setPayChannel(recharge.getPayChannel());
        d.setStatus(recharge.getStatus().name());
        return d;
    }

    public static WalletWithdraw toWithdrawDomain(WalletWithdrawDO d) {
        return WalletWithdraw.builder()
                .id(d.getId())
                .withdrawNo(WithdrawNo.of(d.getWithdrawNo()))
                .accountId(d.getAccountId())
                .amount(d.getAmount() == null ? 0L : d.getAmount())
                .fee(d.getFee() == null ? 0L : d.getFee())
                .bankAccountId(d.getBankAccountId())
                .status(WithdrawStatus.valueOf(d.getStatus()))
                .auditStatus(WithdrawAuditStatus.valueOf(d.getAuditStatus()))
                .createdAt(d.getCreateTime())
                .build();
    }

    public static WalletWithdrawDO toWithdrawDO(WalletWithdraw withdraw) {
        WalletWithdrawDO d = new WalletWithdrawDO();
        d.setId(withdraw.getId());
        d.setWithdrawNo(withdraw.getWithdrawNo().value());
        d.setAccountId(withdraw.getAccountId());
        d.setAmount(withdraw.getAmount());
        d.setFee(withdraw.getFee());
        d.setBankAccountId(withdraw.getBankAccountId());
        d.setStatus(withdraw.getStatus().name());
        d.setAuditStatus(withdraw.getAuditStatus().name());
        return d;
    }

    public static WalletSettlement toSettlementDomain(WalletSettlementDO d) {
        return WalletSettlement.builder()
                .id(d.getId())
                .orderId(d.getOrderId())
                .companionId(d.getCompanionId())
                .orderAmount(d.getOrderAmount() == null ? 0L : d.getOrderAmount())
                .platformFee(d.getPlatformFee() == null ? 0L : d.getPlatformFee())
                .studioFee(d.getStudioFee() == null ? 0L : d.getStudioFee())
                .companionIncome(d.getCompanionIncome() == null ? 0L : d.getCompanionIncome())
                .createdAt(d.getCreateTime())
                .build();
    }

    public static WalletSettlementDO toSettlementDO(WalletSettlement settlement) {
        WalletSettlementDO d = new WalletSettlementDO();
        d.setId(settlement.getId());
        d.setOrderId(settlement.getOrderId());
        d.setCompanionId(settlement.getCompanionId());
        d.setOrderAmount(settlement.getOrderAmount());
        d.setPlatformFee(settlement.getPlatformFee());
        d.setStudioFee(settlement.getStudioFee());
        d.setCompanionIncome(settlement.getCompanionIncome());
        return d;
    }

    public static WalletBankAccount toBankAccountDomain(WalletBankAccountDO d) {
        return WalletBankAccount.builder()
                .id(d.getId())
                .accountId(d.getAccountId())
                .accountType(BankAccountType.valueOf(d.getAccountType()))
                .accountNoEnc(d.getAccountNoEnc())
                .accountNameEnc(d.getAccountNameEnc())
                .isDefault(Boolean.TRUE.equals(d.getIsDefault()))
                .createdAt(d.getCreateTime())
                .build();
    }
}
