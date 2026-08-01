package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_reward_record")
public class RewardRecordDO extends BaseEntity {

    private Long userId;
    private String rewardType;
    private String rewardSource;
    private String sourceId;
    private String rewardPayload;
    private String status;
    private String idempotentKey;

}
