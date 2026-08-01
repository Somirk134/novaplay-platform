package com.novaplay.module.order.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PriceSnapshotDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String pricingType;
    private Integer quantity;
    private Long unitPrice;
    private Long totalAmount;
    private Long discountAmount;
    private Long couponAmount;
    private Long redPacketAmount;
    private Long pointDeductAmount;
    private BigDecimal platformFeeRate;
    private Long platformFee;
    private Long studioFee;
    private Long companionIncome;
    private Long payAmount;
}
