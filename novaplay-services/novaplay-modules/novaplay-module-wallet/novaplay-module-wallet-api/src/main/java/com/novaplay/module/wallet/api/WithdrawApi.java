package com.novaplay.module.wallet.api;

import com.novaplay.module.wallet.api.dto.AuditWithdrawRequest;
import com.novaplay.module.wallet.api.dto.WithdrawDTO;
import com.novaplay.module.wallet.api.dto.WithdrawRequest;
import java.util.Optional;

public interface WithdrawApi {
    String applyWithdraw(WithdrawRequest request);
    void auditWithdraw(AuditWithdrawRequest request);
    Optional<WithdrawDTO> getByWithdrawNo(String withdrawNo);
}
