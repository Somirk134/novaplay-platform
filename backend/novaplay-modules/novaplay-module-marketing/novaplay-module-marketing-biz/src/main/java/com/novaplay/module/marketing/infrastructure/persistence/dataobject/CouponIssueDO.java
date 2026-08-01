package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_coupon")
public class CouponIssueDO extends BaseEntity {

    private String issueCode;
    private Long templateId;
    private Long campaignId;
    private Integer totalCount;
    private Integer claimedCount;
    private Integer remainingCount;
    private Integer perUserLimit;
    private java.time.LocalDateTime issueStartAt;
    private java.time.LocalDateTime issueEndAt;
    private String status;
    private String channel;

}
