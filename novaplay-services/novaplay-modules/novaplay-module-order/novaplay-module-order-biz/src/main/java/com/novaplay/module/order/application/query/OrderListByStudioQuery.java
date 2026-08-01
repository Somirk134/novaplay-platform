package com.novaplay.module.order.application.query;

import lombok.Data;

@Data
public class OrderListByStudioQuery {

    private Long studioId;
    private int limit;
}
