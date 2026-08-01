package com.novaplay.module.payment.application.command;

import com.novaplay.module.payment.domain.enums.PayScene;
import lombok.Data;

@Data
public class InitiatePayCommand {

    private Long paymentId;
    private Long userId;
    private PayScene payScene;
}
