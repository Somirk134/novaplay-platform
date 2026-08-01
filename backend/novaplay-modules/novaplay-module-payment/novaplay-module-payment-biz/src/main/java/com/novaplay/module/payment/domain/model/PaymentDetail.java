package com.novaplay.module.payment.domain.model;

import com.novaplay.module.payment.domain.enums.PayType;
import com.novaplay.module.payment.domain.enums.PaymentStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Payment detail line (combo-pay flow record) within the Payment aggregate.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentDetail {

    private Long id;
    private Long paymentId;
    private PayType payType;
    private Long amount;
    private Long refId;
    private PaymentStatus status;
}
