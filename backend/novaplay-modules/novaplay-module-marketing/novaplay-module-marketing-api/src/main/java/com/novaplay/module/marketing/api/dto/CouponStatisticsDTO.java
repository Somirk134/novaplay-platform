package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CouponStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long templateId;
    private Long issueId;
    private Long claimedCount;
    private Long redeemedCount;
    private Long totalDiscountAmount;
}
