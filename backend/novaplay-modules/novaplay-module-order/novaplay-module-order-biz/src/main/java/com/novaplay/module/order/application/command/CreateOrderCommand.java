package com.novaplay.module.order.application.command;

import com.novaplay.module.order.domain.enums.FulfillType;
import lombok.Data;

@Data
public class CreateOrderCommand {

    private Long userId;
    private Long companionId;
    private Long studioId;
    private Long gameId;
    private Long serviceId;
    private FulfillType fulfillType;
    private Long demandId;
    private String pricingType;
    private Integer quantity;
    private Long couponId;
    private Long discountAmount;
    private Long pointDeductAmount;
    private String userRemark;
}
