package com.novaplay.module.order.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_order")
public class OrderOrderDO extends BaseEntity {

    private String orderNo;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private Long gameId;
    private Long serviceId;
    private String fulfillType;
    private Long demandId;
    private String status;
    private String pricingType;
    private Integer quantity;
    private Long unitPrice;
    private Long totalAmount;
    private Long discountAmount;
    private Long couponId;
    private Long pointDeductAmount;
    private Long payAmount;
    private BigDecimal platformFeeRate;
    private Long platformFee;
    private String userRemark;
    private String rejectReason;
    private LocalDateTime paidAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime serviceStartAt;
    private LocalDateTime serviceEndAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime expirePayAt;
    private LocalDateTime expireAcceptAt;
    private Boolean abnormal;
    private String extJson;
}
