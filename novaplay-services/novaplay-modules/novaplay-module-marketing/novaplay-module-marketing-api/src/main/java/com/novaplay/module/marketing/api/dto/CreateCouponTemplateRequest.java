package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateCouponTemplateRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String templateCode;
    private String templateName;
    private String couponType;
    private Long discountValue;
    private Long thresholdAmount;
    private Long maxDiscountAmount;
    private String validType;
    private Integer validDays;
    private LocalDateTime validStartAt;
    private LocalDateTime validEndAt;
    private String scopeType;
    private List<Long> scopeIds;
    private String description;
}
