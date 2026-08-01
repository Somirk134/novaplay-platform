package com.novaplay.module.wallet.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;

public record WithdrawNo(String value) {
    public WithdrawNo {
        if (value == null || value.isBlank()) {
            throw new BusinessException(WalletErrorCode.AMOUNT_INVALID);
        }
    }

    public static WithdrawNo of(String value) {
        return new WithdrawNo(value);
    }
}
