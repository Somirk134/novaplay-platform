package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_task_record")
public class TaskRecordDO extends BaseEntity {

    private Long userId;
    private Long taskId;
    private Integer progress;
    private String status;
    private java.time.LocalDateTime completedAt;
    private java.time.LocalDateTime rewardedAt;

}
