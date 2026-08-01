package com.novaplay.module.wallet.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.wallet.application.command.*;
import com.novaplay.module.wallet.domain.enums.*;
import com.novaplay.module.wallet.domain.event.*;
import com.novaplay.module.wallet.domain.gateway.WalletCacheGateway;
import com.novaplay.module.wallet.domain.model.*;
import com.novaplay.module.wallet.domain.model.vo.RechargeNo;
import com.novaplay.module.wallet.domain.model.vo.TxNo;
import com.novaplay.module.wallet.domain.repository.*;
import com.novaplay.module.wallet.domain.service.WalletDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class WalletApplicationService {
    private static final String TX_PREFIX = "T";
    private static final String RECHARGE_PREFIX = "RC";

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final FreezeRecordRepository freezeRecordRepository;
    private final EscrowRepository escrowRepository;
    private final RechargeRepository rechargeRepository;
    private final SettlementRepository settlementRepository;
    private final WalletDomainService walletDomainService;
    private final WalletCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long createWallet(CreateWalletCommand cmd) {
        OwnerType ownerType = OwnerType.valueOf(cmd.getOwnerType());
        walletRepository.findByOwner(cmd.getOwnerId(), ownerType).ifPresent(w -> {
            throw new BusinessException(WalletErrorCode.DUPLICATE_WALLET);
        });
        LocalDateTime now = LocalDateTime.now(clock);
        Wallet wallet = walletRepository.save(WalletFactory.create(cmd.getOwnerId(), ownerType, now));
        evictWallet(wallet);
        eventPublisher.publish(new WalletCreatedEvent(wallet.getId(), wallet.getOwnerId(), ownerType.name()));
        return wallet.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void freezeBalance(FreezeBalanceCommand cmd) {
        OwnerType ownerType = OwnerType.valueOf(cmd.getOwnerType());
        Wallet wallet = walletDomainService.requireWallet(cmd.getOwnerId(), ownerType);
        if (cmd.getIdempotentKey() != null && transactionRepository.findByTxNo(cmd.getIdempotentKey()).isPresent()) {
            return;
        }
        FreezeType freezeType = cmd.getFreezeType() == null ? FreezeType.ORDER_PAY : FreezeType.valueOf(cmd.getFreezeType());
        LocalDateTime now = LocalDateTime.now(clock);
        wallet.freeze(cmd.getAmount());
        WalletFreezeRecord record = WalletFactory.createFreeze(wallet.getId(), cmd.getAmount(), freezeType, cmd.getOrderId(), now);
        freezeRecordRepository.save(record);
        String txNo = cmd.getIdempotentKey() != null ? cmd.getIdempotentKey() : TX_PREFIX + idService.nextIdStr();
        WalletTransaction tx = wallet.debit(TxNo.of(txNo), TxType.FREEZE, cmd.getAmount(), "FREEZE", cmd.getOrderId(), null, now);
        tx = transactionRepository.save(assignAccount(tx, wallet.getId()));
        walletRepository.update(wallet);
        evictWallet(wallet);
        publishBalanceChanged(wallet, tx);
        eventPublisher.publish(new WalletFrozenEvent(wallet.getId(), cmd.getAmount(), freezeType.name(), cmd.getOrderId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void unfreezeBalance(UnfreezeBalanceCommand cmd) {
        OwnerType ownerType = OwnerType.valueOf(cmd.getOwnerType());
        Wallet wallet = walletDomainService.requireWallet(cmd.getOwnerId(), ownerType);
        if (cmd.getIdempotentKey() != null && transactionRepository.findByTxNo(cmd.getIdempotentKey()).isPresent()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        wallet.unfreeze(cmd.getAmount());
        freezeRecordRepository.findActiveByBiz(wallet.getId(), cmd.getOrderId(), FreezeType.ORDER_PAY)
                .ifPresent(r -> { r.release(); freezeRecordRepository.update(r); });
        String txNo = cmd.getIdempotentKey() != null ? cmd.getIdempotentKey() : TX_PREFIX + idService.nextIdStr();
        WalletTransaction tx = wallet.credit(TxNo.of(txNo), TxType.UNFREEZE, cmd.getAmount(), "UNFREEZE", cmd.getOrderId(), null, now);
        tx = transactionRepository.save(assignAccount(tx, wallet.getId()));
        walletRepository.update(wallet);
        evictWallet(wallet);
        publishBalanceChanged(wallet, tx);
        eventPublisher.publish(new WalletUnfrozenEvent(wallet.getId(), cmd.getAmount(), cmd.getOrderId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void freezeEscrow(FreezeEscrowCommand cmd) {
        if (escrowRepository.findByOrderId(cmd.getOrderId()).isPresent()) {
            return;
        }
        Wallet wallet = walletDomainService.requireWallet(cmd.getUserId(), OwnerType.USER);
        LocalDateTime now = LocalDateTime.now(clock);
        wallet.freeze(cmd.getAmount());
        WalletEscrow escrow = WalletFactory.createEscrow(cmd.getOrderId(), cmd.getUserId(), cmd.getAmount(), now);
        escrowRepository.save(escrow);
        freezeRecordRepository.save(WalletFactory.createFreeze(wallet.getId(), cmd.getAmount(), FreezeType.ESCROW, cmd.getOrderId(), now));
        String txNo = cmd.getIdempotentKey() != null ? cmd.getIdempotentKey() : TX_PREFIX + idService.nextIdStr();
        WalletTransaction tx = wallet.debit(TxNo.of(txNo), TxType.FREEZE, cmd.getAmount(), "ESCROW", cmd.getOrderId(), null, now);
        transactionRepository.save(assignAccount(tx, wallet.getId()));
        walletRepository.update(wallet);
        evictWallet(wallet);
        publishBalanceChanged(wallet, tx);
        eventPublisher.publish(new WalletFrozenEvent(wallet.getId(), cmd.getAmount(), FreezeType.ESCROW.name(), cmd.getOrderId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void releaseEscrow(ReleaseEscrowCommand cmd) {
        WalletEscrow escrow = escrowRepository.findByOrderId(cmd.getOrderId()).orElse(null);
        if (escrow == null || escrow.getStatus() != EscrowStatus.ESCROWED) {
            return;
        }
        Wallet wallet = walletDomainService.requireWallet(escrow.getUserId(), OwnerType.USER);
        LocalDateTime now = LocalDateTime.now(clock);
        wallet.unfreeze(escrow.getEscrowAmount());
        escrow.refund();
        escrowRepository.update(escrow);
        freezeRecordRepository.findActiveByBiz(wallet.getId(), cmd.getOrderId(), FreezeType.ESCROW)
                .ifPresent(r -> { r.release(); freezeRecordRepository.update(r); });
        String txNo = TX_PREFIX + idService.nextIdStr();
        WalletTransaction tx = wallet.credit(TxNo.of(txNo), TxType.UNFREEZE, escrow.getEscrowAmount(), "ESCROW_REFUND", cmd.getOrderId(), null, now);
        transactionRepository.save(assignAccount(tx, wallet.getId()));
        walletRepository.update(wallet);
        evictWallet(wallet);
        publishBalanceChanged(wallet, tx);
        eventPublisher.publish(new WalletUnfrozenEvent(wallet.getId(), escrow.getEscrowAmount(), cmd.getOrderId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void settleIncome(SettleIncomeCommand cmd) {
        if (settlementRepository.findByOrderId(cmd.getOrderId()).isPresent()) {
            return;
        }
        WalletEscrow escrow = walletDomainService.requireEscrow(cmd.getOrderId());
        if (escrow.getStatus() == EscrowStatus.SETTLED) {
            return;
        }
        Wallet userWallet = walletDomainService.requireWallet(escrow.getUserId(), OwnerType.USER);
        LocalDateTime now = LocalDateTime.now(clock);
        userWallet.consumeFrozen(TxNo.of(TX_PREFIX + idService.nextIdStr()), escrow.getEscrowAmount(), "ORDER_PAY", cmd.getOrderId(), null, now);
        escrow.settle(now);
        escrowRepository.update(escrow);
        freezeRecordRepository.findActiveByBiz(userWallet.getId(), cmd.getOrderId(), FreezeType.ESCROW)
                .ifPresent(r -> { r.release(); freezeRecordRepository.update(r); });
        walletRepository.update(userWallet);

        long companionIncome = cmd.getCompanionIncome() == null ? 0L : cmd.getCompanionIncome();
        long studioFee = cmd.getStudioFee() == null ? 0L : cmd.getStudioFee();
        if (companionIncome > 0 && cmd.getCompanionId() != null) {
            creditIncome(cmd.getCompanionId(), OwnerType.COMPANION, companionIncome, cmd.getOrderId(), now);
        }
        if (studioFee > 0 && cmd.getStudioId() != null) {
            creditIncome(cmd.getStudioId(), OwnerType.STUDIO, studioFee, cmd.getOrderId(), now);
        }
        WalletSettlement settlement = WalletSettlement.builder()
                .orderId(cmd.getOrderId())
                .companionId(cmd.getCompanionId())
                .orderAmount(cmd.getOrderAmount())
                .platformFee(cmd.getPlatformFee())
                .studioFee(studioFee)
                .companionIncome(companionIncome)
                .createdAt(now)
                .build();
        settlementRepository.save(settlement);
        evictWallet(userWallet);
    }

    @Transactional(rollbackFor = Exception.class)
    public String applyRecharge(ApplyRechargeCommand cmd) {
        OwnerType ownerType = OwnerType.valueOf(cmd.getOwnerType());
        Wallet wallet = walletDomainService.requireWallet(cmd.getOwnerId(), ownerType);
        LocalDateTime now = LocalDateTime.now(clock);
        String rechargeNo = RECHARGE_PREFIX + idService.nextIdStr();
        WalletRecharge recharge = WalletFactory.createRecharge(RechargeNo.of(rechargeNo), wallet.getId(), cmd.getAmount(), cmd.getPayChannel(), now);
        rechargeRepository.save(recharge);
        return rechargeNo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void completeRecharge(String rechargeNo, Long amount) {
        WalletRecharge recharge = rechargeRepository.findByRechargeNo(rechargeNo)
                .orElseThrow(() -> new BusinessException(WalletErrorCode.RECHARGE_NOT_FOUND));
        if (recharge.getStatus() == RechargeStatus.SUCCESS) {
            return;
        }
        Wallet wallet = walletDomainService.requireWallet(recharge.getAccountId());
        LocalDateTime now = LocalDateTime.now(clock);
        String txNo = TX_PREFIX + idService.nextIdStr();
        WalletTransaction tx = wallet.credit(TxNo.of(txNo), TxType.RECHARGE, amount, "RECHARGE", recharge.getId(), rechargeNo, now);
        transactionRepository.save(assignAccount(tx, wallet.getId()));
        recharge.success();
        rechargeRepository.update(recharge);
        walletRepository.update(wallet);
        evictWallet(wallet);
        publishBalanceChanged(wallet, tx);
    }

    private void creditIncome(Long ownerId, OwnerType ownerType, long amount, Long orderId, LocalDateTime now) {
        Wallet wallet = walletRepository.findByOwner(ownerId, ownerType)
                .orElseGet(() -> walletRepository.save(WalletFactory.create(ownerId, ownerType, now)));
        String txNo = TX_PREFIX + idService.nextIdStr();
        WalletTransaction tx = wallet.credit(TxNo.of(txNo), TxType.SETTLEMENT, amount, "SETTLEMENT", orderId, null, now);
        transactionRepository.save(assignAccount(tx, wallet.getId()));
        walletRepository.update(wallet);
        evictWallet(wallet);
        publishBalanceChanged(wallet, tx);
    }

    private WalletTransaction assignAccount(WalletTransaction tx, Long accountId) {
        return WalletTransaction.builder()
                .txNo(tx.getTxNo())
                .accountId(accountId)
                .txType(tx.getTxType())
                .direction(tx.getDirection())
                .amount(tx.getAmount())
                .balanceBefore(tx.getBalanceBefore())
                .balanceAfter(tx.getBalanceAfter())
                .bizType(tx.getBizType())
                .bizId(tx.getBizId())
                .bizNo(tx.getBizNo())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    private void publishBalanceChanged(Wallet wallet, WalletTransaction tx) {
        eventPublisher.publish(new WalletBalanceChangedEvent(wallet.getId(), wallet.getAvailableAmount(), wallet.getFrozenAmount(), tx.getTxNo().value()));
        eventPublisher.publish(new WalletTransactionCreatedEvent(tx.getId(), tx.getTxNo().value(), wallet.getId(), tx.getTxType().name(), tx.getAmount()));
    }

    private void evictWallet(Wallet wallet) {
        cacheGateway.evictBalance(wallet.getId());
        cacheGateway.evictDetail(wallet.getId());
        cacheGateway.evictTransaction(wallet.getId());
        cacheGateway.evictFreeze(wallet.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void manageWalletStatus(ManageWalletStatusCommand cmd) {
        Wallet wallet = walletDomainService.requireWallet(cmd.getAccountId());
        switch (cmd.getAction()) {
            case "ENABLE" -> wallet.enable();
            case "FREEZE" -> wallet.freezeAccount();
            case "CLOSE" -> wallet.close();
            default -> throw new BusinessException(WalletErrorCode.INVALID_WALLET_STATUS);
        }
        walletRepository.update(wallet);
        evictWallet(wallet);
    }

    @Transactional(rollbackFor = Exception.class)
    public void adjustBalance(AdjustBalanceCommand cmd) {
        if (cmd.getIdempotentKey() != null && transactionRepository.findByTxNo(cmd.getIdempotentKey()).isPresent()) {
            return;
        }
        Wallet wallet = walletDomainService.requireWallet(cmd.getAccountId());
        LocalDateTime now = LocalDateTime.now(clock);
        String txNo = cmd.getIdempotentKey() != null ? cmd.getIdempotentKey() : TX_PREFIX + idService.nextIdStr();
        WalletTransaction tx;
        if ("IN".equalsIgnoreCase(cmd.getDirection())) {
            tx = wallet.credit(TxNo.of(txNo), TxType.SETTLEMENT, cmd.getAmount(), "ADJUST", wallet.getId(), cmd.getReason(), now);
        } else {
            tx = wallet.debit(TxNo.of(txNo), TxType.SETTLEMENT, cmd.getAmount(), "ADJUST", wallet.getId(), cmd.getReason(), now);
        }
        transactionRepository.save(assignAccount(tx, wallet.getId()));
        walletRepository.update(wallet);
        evictWallet(wallet);
        publishBalanceChanged(wallet, tx);
    }
}
