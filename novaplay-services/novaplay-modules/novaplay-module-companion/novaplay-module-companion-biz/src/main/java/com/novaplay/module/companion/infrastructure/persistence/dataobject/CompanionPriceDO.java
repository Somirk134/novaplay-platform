package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_price")
public class CompanionPriceDO extends BaseEntity {
    private Long serviceId;
    private Long companionId;
    private String pricingType;
    private String pricingLabel;
    private Long unitPrice;
    private Long packagePrice;
    private Integer minQuantity;
    private Integer maxQuantity;
    private Integer periodMinutes;
    private Boolean isDefault;
    private String status;
}
