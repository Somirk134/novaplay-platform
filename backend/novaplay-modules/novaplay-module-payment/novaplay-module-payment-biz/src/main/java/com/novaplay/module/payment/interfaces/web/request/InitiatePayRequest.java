package com.novaplay.module.payment.interfaces.web.request;

import lombok.Data;

@Data
public class InitiatePayRequest {

    private Long userId;
    private String payScene;
}
