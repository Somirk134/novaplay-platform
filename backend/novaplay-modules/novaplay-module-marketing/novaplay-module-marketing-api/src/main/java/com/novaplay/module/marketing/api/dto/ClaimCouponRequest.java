package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ClaimCouponRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long issueId;
    private String channel;
}
