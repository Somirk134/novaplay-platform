package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_position")
public class CompanionPositionDO extends BaseEntity {
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gamePositionId;
    private String positionCode;
    private String positionName;
    private Boolean isPrimary;
    private Integer sortOrder;
}
