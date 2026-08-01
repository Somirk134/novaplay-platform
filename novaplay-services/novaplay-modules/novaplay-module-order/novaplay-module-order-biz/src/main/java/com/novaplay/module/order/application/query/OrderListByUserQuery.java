package com.novaplay.module.order.application.query;

import lombok.Data;

@Data
public class OrderListByUserQuery {

    private Long userId;
    private int limit;
}
