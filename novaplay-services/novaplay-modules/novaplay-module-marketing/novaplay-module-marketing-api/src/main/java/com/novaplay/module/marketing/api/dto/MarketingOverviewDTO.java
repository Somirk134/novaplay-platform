package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class MarketingOverviewDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long totalCouponsClaimed;
    private Long totalCouponsRedeemed;
    private Long activeMemberships;
    private Long checkInsToday;
    private Long invitesSucceeded;
}
