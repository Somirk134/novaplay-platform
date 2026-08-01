package com.novaplay.module.wallet.infrastructure.api;

import com.novaplay.module.wallet.api.WithdrawApi;
import com.novaplay.module.wallet.api.dto.AuditWithdrawRequest;
import com.novaplay.module.wallet.api.dto.WithdrawDTO;
import com.novaplay.module.wallet.api.dto.WithdrawRequest;
import com.novaplay.module.wallet.application.assembler.WalletAssembler;
import com.novaplay.module.wallet.application.command.ApplyWithdrawCommand;
import com.novaplay.module.wallet.application.command.AuditWithdrawCommand;
import com.novaplay.module.wallet.application.service.WithdrawApplicationService;
import com.novaplay.module.wallet.domain.repository.WithdrawRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class WithdrawApiImpl implements WithdrawApi {
    private final WithdrawApplicationService withdrawApplicationService;
    private final WithdrawRepository withdrawRepository;

    @Override
    public String applyWithdraw(WithdrawRequest request) {
        ApplyWithdrawCommand cmd = new ApplyWithdrawCommand();
        cmd.setOwnerId(request.getOwnerId());
        cmd.setOwnerType(request.getOwnerType());
        cmd.setAmount(request.getAmount());
        cmd.setBankAccountId(request.getBankAccountId());
        cmd.setIdempotentKey(request.getIdempotentKey());
        return withdrawApplicationService.applyWithdraw(cmd);
    }

    @Override
    public void auditWithdraw(AuditWithdrawRequest request) {
        AuditWithdrawCommand cmd = new AuditWithdrawCommand();
        cmd.setWithdrawId(request.getWithdrawId());
        cmd.setAuditStatus(request.getAuditStatus());
        cmd.setRemark(request.getRemark());
        withdrawApplicationService.auditWithdraw(cmd);
    }

    @Override
    public Optional<WithdrawDTO> getByWithdrawNo(String withdrawNo) {
        return withdrawRepository.findByWithdrawNo(withdrawNo).map(WalletAssembler::toApiWithdraw);
    }
}
