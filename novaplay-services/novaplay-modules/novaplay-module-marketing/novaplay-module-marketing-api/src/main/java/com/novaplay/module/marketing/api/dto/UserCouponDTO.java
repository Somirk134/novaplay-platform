package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class UserCouponDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long id;
    private Long userId;
    private Long templateId;
    private Long issueId;
    private String couponCode;
    private String status;
    private LocalDateTime claimedAt;
    private LocalDateTime expireAt;
    private Long discountAmount;
}
