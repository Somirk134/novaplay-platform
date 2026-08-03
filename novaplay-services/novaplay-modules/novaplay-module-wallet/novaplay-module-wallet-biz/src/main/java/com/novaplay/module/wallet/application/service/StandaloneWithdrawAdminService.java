package com.novaplay.module.wallet.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.application.assembler.WalletAssembler;
import com.novaplay.module.wallet.application.dto.WithdrawDetailDTO;
import com.novaplay.module.wallet.application.dto.WithdrawSearchResultDTO;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;
import com.novaplay.module.wallet.domain.enums.WithdrawAuditStatus;
import com.novaplay.module.wallet.domain.enums.WithdrawStatus;
import com.novaplay.module.wallet.domain.model.WalletWithdraw;
import com.novaplay.module.wallet.domain.model.vo.WithdrawNo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Profile("standalone")
public class StandaloneWithdrawAdminService {

    private final Map<Long, WalletWithdraw> withdrawals = new ConcurrentHashMap<>();

    public StandaloneWithdrawAdminService() {
        List.of(
                seed(710282L, "WD2025052800931", 1000456L, 280000L, 1400L, 90031L,
                        WithdrawStatus.PENDING, WithdrawAuditStatus.PENDING, LocalDateTime.of(2025, 5, 28, 14, 15, 47)),
                seed(710281L, "WD2025052800930", 1000457L, 88000L, 440L, 90032L,
                        WithdrawStatus.PROCESSING, WithdrawAuditStatus.APPROVED, LocalDateTime.of(2025, 5, 28, 14, 8, 33)),
                seed(710280L, "WD2025052800929", 1000458L, 50000L, 250L, 90033L,
                        WithdrawStatus.SUCCESS, WithdrawAuditStatus.APPROVED, LocalDateTime.of(2025, 5, 28, 13, 58, 12))
        ).forEach(withdraw -> withdrawals.put(withdraw.getId(), withdraw));
    }

    public WithdrawSearchResultDTO search(String withdrawNo, Long accountId, String status,
                                           String auditStatus, int page, int size) {
        WithdrawStatus withdrawStatus = status == null || status.isBlank() ? null : WithdrawStatus.valueOf(status);
        WithdrawAuditStatus reviewStatus = auditStatus == null || auditStatus.isBlank()
                ? null : WithdrawAuditStatus.valueOf(auditStatus);
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        List<WalletWithdraw> filtered = withdrawals.values().stream()
                .filter(w -> withdrawNo == null || withdrawNo.isBlank() || w.getWithdrawNo().value().contains(withdrawNo))
                .filter(w -> accountId == null || accountId.equals(w.getAccountId()))
                .filter(w -> withdrawStatus == null || w.getStatus() == withdrawStatus)
                .filter(w -> reviewStatus == null || w.getAuditStatus() == reviewStatus)
                .sorted(Comparator.comparing(WalletWithdraw::getCreatedAt).reversed())
                .toList();
        return WithdrawSearchResultDTO.builder()
                .total(filtered.size())
                .items(filtered.stream().skip((long) safePage * safeSize).limit(safeSize)
                        .map(WalletAssembler::toWithdrawDetail).toList())
                .build();
    }

    public WithdrawDetailDTO getDetail(Long withdrawId) {
        return WalletAssembler.toWithdrawDetail(requireWithdraw(withdrawId));
    }

    public void audit(Long withdrawId, String auditStatus) {
        WalletWithdraw withdraw = requireWithdraw(withdrawId);
        WithdrawAuditStatus target = WithdrawAuditStatus.valueOf(auditStatus);
        if (target == WithdrawAuditStatus.APPROVED) {
            withdraw.approve();
            withdraw.markProcessing();
            withdraw.success();
        } else if (target == WithdrawAuditStatus.REJECTED) {
            withdraw.reject();
        } else {
            throw new BusinessException(WalletErrorCode.INVALID_WITHDRAW_STATUS);
        }
    }

    private WalletWithdraw requireWithdraw(Long withdrawId) {
        WalletWithdraw withdraw = withdrawals.get(withdrawId);
        if (withdraw == null) {
            throw new BusinessException(WalletErrorCode.WITHDRAW_NOT_FOUND);
        }
        return withdraw;
    }

    private static WalletWithdraw seed(Long id, String withdrawNo, Long accountId, long amount, long fee,
                                       Long bankAccountId, WithdrawStatus status,
                                       WithdrawAuditStatus auditStatus, LocalDateTime createdAt) {
        return WalletWithdraw.builder().id(id).withdrawNo(WithdrawNo.of(withdrawNo)).accountId(accountId)
                .amount(amount).fee(fee).bankAccountId(bankAccountId).status(status)
                .auditStatus(auditStatus).createdAt(createdAt).build();
    }
}
