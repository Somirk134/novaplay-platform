package com.novaplay.module.wallet.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;
import com.novaplay.module.wallet.domain.model.*;
import com.novaplay.module.wallet.domain.repository.*;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class WalletDomainService {
    private final WalletRepository walletRepository;
    private final WithdrawRepository withdrawRepository;
    private final EscrowRepository escrowRepository;

    public Wallet requireWallet(Long accountId) {
        return walletRepository.findById(accountId)
                .orElseThrow(() -> new BusinessException(WalletErrorCode.WALLET_NOT_FOUND));
    }

    public Wallet requireWallet(Long ownerId, OwnerType ownerType) {
        return walletRepository.findByOwner(ownerId, ownerType)
                .orElseThrow(() -> new BusinessException(WalletErrorCode.WALLET_NOT_FOUND));
    }

    public WalletWithdraw requireWithdraw(Long withdrawId) {
        return withdrawRepository.findById(withdrawId)
                .orElseThrow(() -> new BusinessException(WalletErrorCode.WITHDRAW_NOT_FOUND));
    }

    public WalletEscrow requireEscrow(Long orderId) {
        return escrowRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BusinessException(WalletErrorCode.ESCROW_NOT_FOUND));
    }
}
