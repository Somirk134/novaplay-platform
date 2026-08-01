package com.novaplay.module.wallet.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;

public record TxNo(String value) {
    public TxNo {
        if (value == null || value.isBlank()) {
            throw new BusinessException(WalletErrorCode.AMOUNT_INVALID);
        }
    }

    public static TxNo of(String value) {
        return new TxNo(value);
    }
}
