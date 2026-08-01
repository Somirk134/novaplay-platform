package com.novaplay.module.payment.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;

public record PaymentNo(String value) {

    public PaymentNo {
        if (value == null || value.isBlank()) {
            throw new BusinessException(PaymentErrorCode.AMOUNT_INVALID);
        }
    }

    public static PaymentNo of(String value) {
        return new PaymentNo(value);
    }
}
