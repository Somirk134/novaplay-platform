package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_growth_level")
public class GrowthLevelDO extends BaseEntity {

    private String levelCode;
    private String levelName;
    private Integer minGrowthValue;
    private Integer maxGrowthValue;
    private String ownerType;
    private String privilegesJson;
    private Integer sortOrder;
    private String status;

}
