package com.novaplay.module.order.interfaces.web.request;

import lombok.Data;

@Data
public class CancelOrderRequest {

    private Long userId;
    private String reason;
}
