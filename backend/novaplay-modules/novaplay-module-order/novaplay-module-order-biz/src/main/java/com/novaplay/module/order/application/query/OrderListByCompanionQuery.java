package com.novaplay.module.order.application.query;

import lombok.Data;

@Data
public class OrderListByCompanionQuery {

    private Long companionId;
    private int limit;
}
