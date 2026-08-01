package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_campaign_participant")
public class CampaignParticipantDO extends BaseEntity {
    private Long campaignId;
    private Long userId;
    private String joinSource;
    private java.time.LocalDateTime joinAt;
    private String status;
    private String rewardRef;
    private String extJson;
}
