package com.novaplay.module.order.interfaces.web.request;

import lombok.Data;

@Data
public class CreateOrderRequest {

    private Long userId;
    private Long companionId;
    private Long studioId;
    private Long gameId;
    private Long serviceId;
    private String fulfillType;
    private Long demandId;
    private String pricingType;
    private Integer quantity;
    private Long couponId;
    private Long discountAmount;
    private Long pointDeductAmount;
    private String userRemark;
}
