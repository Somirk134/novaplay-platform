package com.novaplay.module.order.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item")
public class OrderItemDO extends BaseEntity {

    private Long orderId;
    private Long serviceId;
    private String serviceTitle;
    private Long gameId;
    private String gameName;
    private String pricingType;
    private Integer quantity;
    private Long unitPrice;
    private Long subtotalAmount;
}
