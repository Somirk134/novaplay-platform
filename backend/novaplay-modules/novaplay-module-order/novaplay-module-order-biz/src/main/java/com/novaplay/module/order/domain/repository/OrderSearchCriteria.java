package com.novaplay.module.order.domain.repository;

import com.novaplay.module.order.domain.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderSearchCriteria {

    private Long userId;
    private Long companionId;
    private Long studioId;
    private OrderStatus status;
    private String orderNo;
    private LocalDateTime createdFrom;
    private LocalDateTime createdTo;
}
