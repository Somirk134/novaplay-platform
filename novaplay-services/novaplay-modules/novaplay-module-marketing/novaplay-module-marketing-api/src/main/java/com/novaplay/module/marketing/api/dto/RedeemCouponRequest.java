package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class RedeemCouponRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long userCouponId;
    private Long orderId;
    private Long discountAmount;
    private String idempotentKey;
}
