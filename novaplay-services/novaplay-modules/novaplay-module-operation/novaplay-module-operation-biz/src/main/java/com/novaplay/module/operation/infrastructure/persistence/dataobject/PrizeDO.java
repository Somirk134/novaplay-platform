package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_prize")
public class PrizeDO extends BaseEntity {
    private Long campaignId;
    private String prizeCode;
    private String prizeName;
    private String prizeType;
    private String prizeValueJson;
    private Integer sortOrder;
    private String status;
}
