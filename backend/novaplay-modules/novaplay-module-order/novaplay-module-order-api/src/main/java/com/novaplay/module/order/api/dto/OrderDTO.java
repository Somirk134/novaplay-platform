package com.novaplay.module.order.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class OrderDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private Long gameId;
    private Long serviceId;
    private String fulfillType;
    private String status;
    private String pricingType;
    private Integer quantity;
    private Long unitPrice;
    private Long totalAmount;
    private Long discountAmount;
    private Long payAmount;
    private Long platformFee;
    private LocalDateTime paidAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime serviceStartAt;
    private LocalDateTime serviceEndAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private OrderSnapshotDTO snapshot;
}
