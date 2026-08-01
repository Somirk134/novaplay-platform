package com.novaplay.module.payment.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;

public record RefundNo(String value) {

    public RefundNo {
        if (value == null || value.isBlank()) {
            throw new BusinessException(PaymentErrorCode.AMOUNT_INVALID);
        }
    }

    public static RefundNo of(String value) {
        return new RefundNo(value);
    }
}
