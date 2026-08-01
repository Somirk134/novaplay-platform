package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ClaimCouponResponse implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userCouponId;
    private String couponCode;
    private LocalDateTime expireAt;
}
