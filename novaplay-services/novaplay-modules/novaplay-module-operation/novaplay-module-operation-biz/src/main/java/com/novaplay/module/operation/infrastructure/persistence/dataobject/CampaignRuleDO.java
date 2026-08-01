package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_campaign_rule")
public class CampaignRuleDO extends BaseEntity {
    private Long campaignId;
    private String ruleCode;
    private String ruleType;
    private String ruleExprJson;
    private Integer sortOrder;
    private String status;
}
