package com.novaplay.module.wallet.application.assembler;

import com.novaplay.module.wallet.api.dto.WalletDTO;
import com.novaplay.module.wallet.api.dto.WalletTransactionDTO;
import com.novaplay.module.wallet.api.dto.WithdrawDTO;
import com.novaplay.module.wallet.application.dto.TransactionListItemDTO;
import com.novaplay.module.wallet.application.dto.WalletDetailDTO;
import com.novaplay.module.wallet.application.dto.WalletBalanceDTO;
import com.novaplay.module.wallet.application.dto.WithdrawDetailDTO;
import com.novaplay.module.wallet.domain.model.Wallet;
import com.novaplay.module.wallet.domain.model.WalletTransaction;
import com.novaplay.module.wallet.domain.model.WalletWithdraw;

public final class WalletAssembler {
    private WalletAssembler() {}

    public static WalletDetailDTO toDetailDTO(Wallet wallet) {
        return WalletDetailDTO.builder()
                .accountId(wallet.getId())
                .ownerId(wallet.getOwnerId())
                .ownerType(wallet.getOwnerType().name())
                .availableAmount(wallet.getAvailableAmount())
                .frozenAmount(wallet.getFrozenAmount())
                .totalRecharge(wallet.getTotalRecharge())
                .totalIncome(wallet.getTotalIncome())
                .totalWithdraw(wallet.getTotalWithdraw())
                .status(wallet.getStatus().name())
                .createdAt(wallet.getCreatedAt())
                .build();
    }

    public static WalletBalanceDTO toBalanceDTO(Wallet wallet) {
        return WalletBalanceDTO.builder()
                .accountId(wallet.getId())
                .ownerId(wallet.getOwnerId())
                .ownerType(wallet.getOwnerType().name())
                .availableAmount(wallet.getAvailableAmount())
                .frozenAmount(wallet.getFrozenAmount())
                .status(wallet.getStatus().name())
                .build();
    }

    public static WalletDTO toApiDTO(Wallet wallet) {
        return WalletDTO.builder()
                .accountId(wallet.getId())
                .ownerId(wallet.getOwnerId())
                .ownerType(wallet.getOwnerType().name())
                .availableAmount(wallet.getAvailableAmount())
                .frozenAmount(wallet.getFrozenAmount())
                .totalRecharge(wallet.getTotalRecharge())
                .totalIncome(wallet.getTotalIncome())
                .totalWithdraw(wallet.getTotalWithdraw())
                .status(wallet.getStatus().name())
                .createdAt(wallet.getCreatedAt())
                .build();
    }

    public static com.novaplay.module.wallet.api.dto.WalletBalanceDTO toApiBalance(Wallet wallet) {
        return com.novaplay.module.wallet.api.dto.WalletBalanceDTO.builder()
                .accountId(wallet.getId())
                .ownerId(wallet.getOwnerId())
                .ownerType(wallet.getOwnerType().name())
                .availableAmount(wallet.getAvailableAmount())
                .frozenAmount(wallet.getFrozenAmount())
                .status(wallet.getStatus().name())
                .build();
    }

    public static TransactionListItemDTO toTransactionItem(WalletTransaction tx) {
        return TransactionListItemDTO.builder()
                .id(tx.getId())
                .txNo(tx.getTxNo().value())
                .txType(tx.getTxType().name())
                .direction(tx.getDirection().name())
                .amount(tx.getAmount())
                .balanceAfter(tx.getBalanceAfter())
                .bizType(tx.getBizType())
                .bizNo(tx.getBizNo())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    public static WalletTransactionDTO toApiTransaction(WalletTransaction tx) {
        return WalletTransactionDTO.builder()
                .id(tx.getId())
                .txNo(tx.getTxNo().value())
                .accountId(tx.getAccountId())
                .txType(tx.getTxType().name())
                .direction(tx.getDirection().name())
                .amount(tx.getAmount())
                .balanceBefore(tx.getBalanceBefore())
                .balanceAfter(tx.getBalanceAfter())
                .bizType(tx.getBizType())
                .bizId(tx.getBizId())
                .bizNo(tx.getBizNo())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    public static WithdrawDetailDTO toWithdrawDetail(WalletWithdraw w) {
        return WithdrawDetailDTO.builder()
                .withdrawId(w.getId())
                .withdrawNo(w.getWithdrawNo().value())
                .accountId(w.getAccountId())
                .bankAccountId(w.getBankAccountId())
                .amount(w.getAmount())
                .fee(w.getFee())
                .status(w.getStatus().name())
                .auditStatus(w.getAuditStatus().name())
                .createdAt(w.getCreatedAt())
                .build();
    }

    public static WithdrawDTO toApiWithdraw(WalletWithdraw w) {
        return WithdrawDTO.builder()
                .id(w.getId())
                .withdrawNo(w.getWithdrawNo().value())
                .accountId(w.getAccountId())
                .amount(w.getAmount())
                .fee(w.getFee())
                .bankAccountId(w.getBankAccountId())
                .status(w.getStatus().name())
                .auditStatus(w.getAuditStatus().name())
                .createdAt(w.getCreatedAt())
                .build();
    }
}
