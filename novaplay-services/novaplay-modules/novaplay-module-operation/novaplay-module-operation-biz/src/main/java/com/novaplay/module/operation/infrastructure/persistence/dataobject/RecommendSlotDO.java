package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_recommend_slot")
public class RecommendSlotDO extends BaseEntity {
    private String slotCode;
    private String slotName;
    private String status;
    private String description;
    private String extJson;
}
