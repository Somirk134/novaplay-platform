package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_coupon_template")
public class CouponTemplateDO extends BaseEntity {

    private String templateCode;
    private String templateName;
    private String couponType;
    private Long discountValue;
    private Long thresholdAmount;
    private Long maxDiscountAmount;
    private String validType;
    private Integer validDays;
    private java.time.LocalDateTime validStartAt;
    private java.time.LocalDateTime validEndAt;
    private String scopeType;
    private String scopeIds;
    private String status;
    private String description;
    private String extJson;

}
