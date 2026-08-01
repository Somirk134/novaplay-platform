package com.novaplay.module.order.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderListItemDTO {

    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private String status;
    private Long payAmount;
    private String gameName;
    private String serviceTitle;
    private LocalDateTime createdAt;
}
