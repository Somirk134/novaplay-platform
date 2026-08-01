package com.novaplay.module.wallet.api;

import com.novaplay.module.wallet.api.dto.*;

public interface WalletApi {
    Long createWallet(CreateWalletRequest request);
    void freezeBalance(FreezeBalanceRequest request);
    void unfreezeBalance(UnfreezeBalanceRequest request);
    void freezeEscrow(EscrowRequest request);
    void releaseEscrow(Long orderId);
    void settleIncome(SettlementRequest request);
    String applyRecharge(RechargeRequest request);
}
