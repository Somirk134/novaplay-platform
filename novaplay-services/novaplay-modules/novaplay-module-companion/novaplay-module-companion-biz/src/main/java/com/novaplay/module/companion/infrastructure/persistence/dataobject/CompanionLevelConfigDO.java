package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_level_config")
public class CompanionLevelConfigDO extends BaseEntity {
    private Integer level;
    private String levelName;
    private Integer minGrowthValue;
    private String iconUrl;
    private String privileges;
    private String status;
}
