package com.novaplay.module.wallet.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.wallet.application.command.ApplyRechargeCommand;
import com.novaplay.module.wallet.application.command.ApplyWithdrawCommand;
import com.novaplay.module.wallet.application.command.CreateWalletCommand;
import com.novaplay.module.wallet.application.dto.*;
import com.novaplay.module.wallet.application.query.TransactionSearchQuery;
import com.novaplay.module.wallet.application.query.WalletDetailQuery;
import com.novaplay.module.wallet.application.service.WalletApplicationService;
import com.novaplay.module.wallet.application.service.WalletQueryApplicationService;
import com.novaplay.module.wallet.application.service.WithdrawApplicationService;
import com.novaplay.module.wallet.interfaces.web.request.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
@Profile("!standalone")
public class WalletController {
    private final WalletApplicationService applicationService;
    private final WalletQueryApplicationService queryApplicationService;
    private final WithdrawApplicationService withdrawApplicationService;

    @PostMapping
    public Result<Long> create(@RequestBody CreateWalletRequest request) {
        CreateWalletCommand cmd = new CreateWalletCommand();
        cmd.setOwnerId(request.getOwnerId());
        cmd.setOwnerType(request.getOwnerType());
        return Result.success(applicationService.createWallet(cmd));
    }

    @GetMapping("/{accountId}")
    public Result<WalletDetailDTO> detail(@PathVariable Long accountId) {
        WalletDetailQuery query = new WalletDetailQuery();
        query.setAccountId(accountId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/owner/{ownerId}")
    public Result<WalletBalanceDTO> balance(@PathVariable Long ownerId, @RequestParam String ownerType) {
        return Result.success(queryApplicationService.getBalance(ownerId, ownerType));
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

    @PostMapping("/recharge")
    public Result<String> recharge(@RequestBody RechargeRequest request) {
        ApplyRechargeCommand cmd = new ApplyRechargeCommand();
        cmd.setOwnerId(request.getOwnerId());
        cmd.setOwnerType(request.getOwnerType());
        cmd.setAmount(request.getAmount());
        cmd.setPayChannel(request.getPayChannel());
        cmd.setIdempotentKey(request.getIdempotentKey());
        return Result.success(applicationService.applyRecharge(cmd));
    }

    @PostMapping("/withdraw")
    public Result<String> withdraw(@RequestBody WithdrawRequest request) {
        ApplyWithdrawCommand cmd = new ApplyWithdrawCommand();
        cmd.setOwnerId(request.getOwnerId());
        cmd.setOwnerType(request.getOwnerType());
        cmd.setAmount(request.getAmount());
        cmd.setBankAccountId(request.getBankAccountId());
        cmd.setIdempotentKey(request.getIdempotentKey());
        return Result.success(withdrawApplicationService.applyWithdraw(cmd));
    }
}
