package com.novaplay.module.wallet.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.wallet.application.command.AdjustBalanceCommand;
import com.novaplay.module.wallet.application.command.AuditWithdrawCommand;
import com.novaplay.module.wallet.application.command.ManageWalletStatusCommand;
import com.novaplay.module.wallet.application.dto.TransactionListItemDTO;
import com.novaplay.module.wallet.application.dto.WalletDetailDTO;
import com.novaplay.module.wallet.application.dto.WithdrawDetailDTO;
import com.novaplay.module.wallet.application.dto.WithdrawSearchResultDTO;
import com.novaplay.module.wallet.application.query.TransactionSearchQuery;
import com.novaplay.module.wallet.application.query.WalletDetailQuery;
import com.novaplay.module.wallet.application.query.WithdrawDetailQuery;
import com.novaplay.module.wallet.application.service.WalletApplicationService;
import com.novaplay.module.wallet.application.service.WalletQueryApplicationService;
import com.novaplay.module.wallet.application.service.WithdrawApplicationService;
import com.novaplay.module.wallet.interfaces.web.request.AdjustBalanceRequest;
import com.novaplay.module.wallet.interfaces.web.request.AuditWithdrawRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/wallets")
@RequiredArgsConstructor
@Profile("!standalone")
public class WalletAdminController {
    private final WalletApplicationService applicationService;
    private final WalletQueryApplicationService queryApplicationService;
    private final WithdrawApplicationService withdrawApplicationService;

    @GetMapping("/{accountId}")
    public Result<WalletDetailDTO> detail(@PathVariable Long accountId) {
        WalletDetailQuery query = new WalletDetailQuery();
        query.setAccountId(accountId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/{accountId}/transactions")
    public Result<List<TransactionListItemDTO>> transactions(@PathVariable Long accountId,
                                                           @RequestParam(defaultValue = "0") int offset,
                                                           @RequestParam(defaultValue = "20") int limit) {
        TransactionSearchQuery query = new TransactionSearchQuery();
        query.setAccountId(accountId);
        query.setOffset(offset);
        query.setLimit(limit);
        return Result.success(queryApplicationService.searchTransactions(query));
    }

    @PostMapping("/{accountId}/status/{action}")
    public Result<Void> manageStatus(@PathVariable Long accountId, @PathVariable String action) {
        ManageWalletStatusCommand cmd = new ManageWalletStatusCommand();
        cmd.setAccountId(accountId);
        cmd.setAction(action.toUpperCase());
        applicationService.manageWalletStatus(cmd);
        return Result.success();
    }

    @PostMapping("/{accountId}/adjust")
    public Result<Void> adjustBalance(@PathVariable Long accountId, @RequestBody AdjustBalanceRequest request) {
        AdjustBalanceCommand cmd = new AdjustBalanceCommand();
        cmd.setAccountId(accountId);
        cmd.setAmount(request.getAmount());
        cmd.setDirection(request.getDirection());
        cmd.setReason(request.getReason());
        cmd.setIdempotentKey(request.getIdempotentKey());
        applicationService.adjustBalance(cmd);
        return Result.success();
    }

    @PostMapping("/withdraw/{withdrawId}/audit")
    public Result<Void> auditWithdraw(@PathVariable Long withdrawId, @RequestBody AuditWithdrawRequest request) {
        AuditWithdrawCommand cmd = new AuditWithdrawCommand();
        cmd.setWithdrawId(withdrawId);
        cmd.setAuditStatus(request.getAuditStatus());
        cmd.setRemark(request.getRemark());
        withdrawApplicationService.auditWithdraw(cmd);
        return Result.success();
    }

    @GetMapping("/withdraw")
    public Result<WithdrawSearchResultDTO> withdrawals(
            @RequestParam(required = false) String withdrawNo,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String auditStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(withdrawApplicationService.search(
                withdrawNo, accountId, status, auditStatus, page, size));
    }

    @GetMapping("/withdraw/{withdrawId}")
    public Result<WithdrawDetailDTO> withdrawDetail(@PathVariable Long withdrawId) {
        WithdrawDetailQuery query = new WithdrawDetailQuery();
        query.setWithdrawId(withdrawId);
        return Result.success(withdrawApplicationService.getDetail(query));
    }
}
