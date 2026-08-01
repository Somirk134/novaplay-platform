package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_task")
public class TaskDO extends BaseEntity {

    private String taskCode;
    private String taskName;
    private String taskType;
    private Integer targetValue;
    private String rewardType;
    private String rewardValue;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
    private Integer dailyLimit;

}
