package com.novaplay.module.wallet.infrastructure.api;

import com.novaplay.module.wallet.api.WalletApi;
import com.novaplay.module.wallet.api.dto.*;
import com.novaplay.module.wallet.application.command.*;
import com.novaplay.module.wallet.application.service.WalletApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class WalletApiImpl implements WalletApi {
    private final WalletApplicationService applicationService;

    @Override
    public Long createWallet(CreateWalletRequest request) {
        CreateWalletCommand cmd = new CreateWalletCommand();
        cmd.setOwnerId(request.getOwnerId());
        cmd.setOwnerType(request.getOwnerType());
        return applicationService.createWallet(cmd);
    }

    @Override
    public void freezeBalance(FreezeBalanceRequest request) {
        FreezeBalanceCommand cmd = new FreezeBalanceCommand();
        cmd.setOwnerId(request.getOwnerId());
        cmd.setOwnerType(request.getOwnerType());
        cmd.setOrderId(request.getOrderId());
        cmd.setAmount(request.getAmount());
        cmd.setFreezeType(request.getFreezeType());
        cmd.setIdempotentKey(request.getIdempotentKey());
        applicationService.freezeBalance(cmd);
    }

    @Override
    public void unfreezeBalance(UnfreezeBalanceRequest request) {
        UnfreezeBalanceCommand cmd = new UnfreezeBalanceCommand();
        cmd.setOwnerId(request.getOwnerId());
        cmd.setOwnerType(request.getOwnerType());
        cmd.setOrderId(request.getOrderId());
        cmd.setAmount(request.getAmount());
        cmd.setIdempotentKey(request.getIdempotentKey());
        applicationService.unfreezeBalance(cmd);
    }

    @Override
    public void freezeEscrow(EscrowRequest request) {
        FreezeEscrowCommand cmd = new FreezeEscrowCommand();
        cmd.setOrderId(request.getOrderId());
        cmd.setUserId(request.getUserId());
        cmd.setAmount(request.getAmount());
        cmd.setIdempotentKey(request.getIdempotentKey());
        applicationService.freezeEscrow(cmd);
    }

    @Override
    public void releaseEscrow(Long orderId) {
        ReleaseEscrowCommand cmd = new ReleaseEscrowCommand();
        cmd.setOrderId(orderId);
        applicationService.releaseEscrow(cmd);
    }

    @Override
    public void settleIncome(SettlementRequest request) {
        SettleIncomeCommand cmd = new SettleIncomeCommand();
        cmd.setOrderId(request.getOrderId());
        cmd.setCompanionId(request.getCompanionId());
        cmd.setStudioId(request.getStudioId());
        cmd.setOrderAmount(request.getOrderAmount());
        cmd.setPlatformFee(request.getPlatformFee());
        cmd.setStudioFee(request.getStudioFee());
        cmd.setCompanionIncome(request.getCompanionIncome());
        cmd.setIdempotentKey(request.getIdempotentKey());
        applicationService.settleIncome(cmd);
    }

    @Override
    public String applyRecharge(RechargeRequest request) {
        ApplyRechargeCommand cmd = new ApplyRechargeCommand();
        cmd.setOwnerId(request.getOwnerId());
        cmd.setOwnerType(request.getOwnerType());
        cmd.setAmount(request.getAmount());
        cmd.setPayChannel(request.getPayChannel());
        cmd.setIdempotentKey(request.getIdempotentKey());
        return applicationService.applyRecharge(cmd);
    }
}
