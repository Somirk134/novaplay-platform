package com.novaplay.module.payment.application.command;

import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PayScene;
import lombok.Data;

@Data
public class CreatePaymentCommand {

    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long totalAmount;
    private Long payAmount;
    private Long discountAmount;
    private Long balanceAmount;
    private Long thirdAmount;
    private PayChannel payChannel;
    private PayScene payScene;
    private String idempotentKey;
}
