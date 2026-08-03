package com.novaplay.module.wallet.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.wallet.application.assembler.WalletAssembler;
import com.novaplay.module.wallet.application.command.ApplyWithdrawCommand;
import com.novaplay.module.wallet.application.command.AuditWithdrawCommand;
import com.novaplay.module.wallet.application.dto.WithdrawDetailDTO;
import com.novaplay.module.wallet.application.dto.WithdrawSearchResultDTO;
import com.novaplay.module.wallet.application.query.WithdrawDetailQuery;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;
import com.novaplay.module.wallet.domain.enums.WithdrawAuditStatus;
import com.novaplay.module.wallet.domain.enums.WithdrawStatus;
import com.novaplay.module.wallet.domain.event.WithdrawAppliedEvent;
import com.novaplay.module.wallet.domain.event.WithdrawFailedEvent;
import com.novaplay.module.wallet.domain.event.WithdrawSuccessEvent;
import com.novaplay.module.wallet.domain.gateway.WalletCacheGateway;
import com.novaplay.module.wallet.domain.model.Wallet;
import com.novaplay.module.wallet.domain.model.WalletWithdraw;
import com.novaplay.module.wallet.domain.enums.TxType;
import com.novaplay.module.wallet.domain.model.WalletFactory;
import com.novaplay.module.wallet.domain.model.WalletTransaction;
import com.novaplay.module.wallet.domain.model.vo.TxNo;
import com.novaplay.module.wallet.domain.model.vo.WithdrawNo;
import com.novaplay.module.wallet.domain.repository.BankAccountRepository;
import com.novaplay.module.wallet.domain.repository.WalletRepository;
import com.novaplay.module.wallet.domain.repository.WalletTransactionRepository;
import com.novaplay.module.wallet.domain.repository.WithdrawRepository;
import com.novaplay.module.wallet.domain.repository.WithdrawSearchCriteria;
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
public class WithdrawApplicationService {
    private static final String WITHDRAW_PREFIX = "W";
    private static final long WITHDRAW_FEE = 0L;

    private final WithdrawRepository withdrawRepository;
    private final BankAccountRepository bankAccountRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final WalletDomainService walletDomainService;
    private final WalletCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public String applyWithdraw(ApplyWithdrawCommand cmd) {
        OwnerType ownerType = OwnerType.valueOf(cmd.getOwnerType());
        Wallet wallet = walletDomainService.requireWallet(cmd.getOwnerId(), ownerType);
        bankAccountRepository.findById(cmd.getBankAccountId())
                .orElseThrow(() -> new BusinessException(WalletErrorCode.BANK_ACCOUNT_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock);
        String withdrawNo = WITHDRAW_PREFIX + idService.nextIdStr();
        WalletWithdraw withdraw = WalletFactory.createWithdraw(WithdrawNo.of(withdrawNo), wallet.getId(),
                cmd.getAmount(), WITHDRAW_FEE, cmd.getBankAccountId(), now);
        withdraw = withdrawRepository.save(withdraw);
        cacheGateway.evictWithdraw(withdraw.getId());
        eventPublisher.publish(new WithdrawAppliedEvent(withdraw.getId(), withdrawNo, wallet.getId(), cmd.getAmount()));
        return withdrawNo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditWithdraw(AuditWithdrawCommand cmd) {
        WalletWithdraw withdraw = walletDomainService.requireWithdraw(cmd.getWithdrawId());
        WithdrawAuditStatus auditStatus = WithdrawAuditStatus.valueOf(cmd.getAuditStatus());
        if (auditStatus == WithdrawAuditStatus.APPROVED) {
            withdraw.approve();
            withdraw.markProcessing();
            Wallet wallet = walletDomainService.requireWallet(withdraw.getAccountId());
            LocalDateTime now = LocalDateTime.now(clock);
            WalletTransaction tx = wallet.debit(TxNo.of(WITHDRAW_PREFIX + "TX" + idService.nextIdStr()),
                    TxType.WITHDRAW, withdraw.getAmount(), "WITHDRAW", withdraw.getId(), withdraw.getWithdrawNo().value(), now);
            transactionRepository.save(WalletTransaction.builder()
                    .txNo(tx.getTxNo()).accountId(wallet.getId()).txType(tx.getTxType()).direction(tx.getDirection())
                    .amount(tx.getAmount()).balanceBefore(tx.getBalanceBefore()).balanceAfter(tx.getBalanceAfter())
                    .bizType(tx.getBizType()).bizId(tx.getBizId()).bizNo(tx.getBizNo()).createdAt(tx.getCreatedAt()).build());
            walletRepository.update(wallet);
            withdraw.success();
            withdrawRepository.update(withdraw);
            cacheGateway.evictBalance(wallet.getId());
            cacheGateway.evictDetail(wallet.getId());
            eventPublisher.publish(new WithdrawSuccessEvent(withdraw.getId(), withdraw.getWithdrawNo().value(), wallet.getId(), withdraw.getAmount()));
        } else {
            withdraw.reject();
            withdrawRepository.update(withdraw);
            eventPublisher.publish(new WithdrawFailedEvent(withdraw.getId(), withdraw.getWithdrawNo().value(), withdraw.getAccountId()));
        }
        cacheGateway.evictWithdraw(withdraw.getId());
    }

    public WithdrawDetailDTO getDetail(WithdrawDetailQuery query) {
        WalletWithdraw withdraw = walletDomainService.requireWithdraw(query.getWithdrawId());
        return WalletAssembler.toWithdrawDetail(withdraw);
    }

    public WithdrawSearchResultDTO search(String withdrawNo, Long accountId, String status,
                                           String auditStatus, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        WithdrawSearchCriteria criteria = WithdrawSearchCriteria.builder()
                .withdrawNo(withdrawNo)
                .accountId(accountId)
                .status(status == null || status.isBlank() ? null : WithdrawStatus.valueOf(status))
                .auditStatus(auditStatus == null || auditStatus.isBlank() ? null : WithdrawAuditStatus.valueOf(auditStatus))
                .build();
        return WithdrawSearchResultDTO.builder()
                .total(withdrawRepository.count(criteria))
                .items(withdrawRepository.search(criteria, safePage * safeSize, safeSize).stream()
                        .map(WalletAssembler::toWithdrawDetail).toList())
                .build();
    }
}
