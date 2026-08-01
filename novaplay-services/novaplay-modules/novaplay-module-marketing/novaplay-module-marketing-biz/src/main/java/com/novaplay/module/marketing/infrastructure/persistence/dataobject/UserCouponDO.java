package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_coupon_user")
public class UserCouponDO extends BaseEntity {

    private Long userId;
    private Long templateId;
    private Long issueId;
    private String couponCode;
    private String status;
    private java.time.LocalDateTime claimedAt;
    private java.time.LocalDateTime expireAt;
    private java.time.LocalDateTime lockedAt;
    private Long lockOrderId;
    private java.time.LocalDateTime usedAt;
    private Long usedOrderId;
    private Long discountAmount;
    private String redeemIdempotentKey;

}
