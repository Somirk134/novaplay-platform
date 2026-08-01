package com.novaplay.module.order.interfaces.web.request;

import lombok.Data;

@Data
public class RejectOrderRequest {

    private Long companionId;
    private String reason;
}
