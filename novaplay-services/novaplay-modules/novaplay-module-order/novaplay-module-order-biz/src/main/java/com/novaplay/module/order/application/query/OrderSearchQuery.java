package com.novaplay.module.order.application.query;

import com.novaplay.module.order.domain.enums.OrderStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderSearchQuery {

    private Long userId;
    private Long companionId;
    private Long studioId;
    private OrderStatus status;
    private String orderNo;
    private LocalDateTime createdFrom;
    private LocalDateTime createdTo;
    private int page;
    private int size;
}
