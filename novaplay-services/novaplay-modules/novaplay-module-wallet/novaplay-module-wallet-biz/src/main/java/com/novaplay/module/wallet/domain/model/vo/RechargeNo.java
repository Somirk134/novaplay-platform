package com.novaplay.module.wallet.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;

public record RechargeNo(String value) {
    public RechargeNo {
        if (value == null || value.isBlank()) {
            throw new BusinessException(WalletErrorCode.AMOUNT_INVALID);
        }
    }

    public static RechargeNo of(String value) {
        return new RechargeNo(value);
    }
}
