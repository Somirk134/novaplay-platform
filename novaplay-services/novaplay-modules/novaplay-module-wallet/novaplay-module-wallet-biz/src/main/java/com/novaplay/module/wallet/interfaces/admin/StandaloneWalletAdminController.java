package com.novaplay.module.wallet.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.wallet.application.dto.WithdrawDetailDTO;
import com.novaplay.module.wallet.application.dto.WithdrawSearchResultDTO;
import com.novaplay.module.wallet.application.service.StandaloneWithdrawAdminService;
import com.novaplay.module.wallet.interfaces.web.request.AuditWithdrawRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/wallets")
@RequiredArgsConstructor
@Profile("standalone")
public class StandaloneWalletAdminController {

    private final StandaloneWithdrawAdminService withdrawAdminService;

    @GetMapping("/withdraw")
    public Result<WithdrawSearchResultDTO> withdrawals(
            @RequestParam(required = false) String withdrawNo,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String auditStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(withdrawAdminService.search(
                withdrawNo, accountId, status, auditStatus, page, size));
    }

    @GetMapping("/withdraw/{withdrawId}")
    public Result<WithdrawDetailDTO> withdrawDetail(@PathVariable Long withdrawId) {
        return Result.success(withdrawAdminService.getDetail(withdrawId));
    }

    @PostMapping("/withdraw/{withdrawId}/audit")
    public Result<Void> auditWithdraw(@PathVariable Long withdrawId, @RequestBody AuditWithdrawRequest request) {
        withdrawAdminService.audit(withdrawId, request.getAuditStatus());
        return Result.success();
    }
}
