package com.novaplay.module.marketing.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_growth")
public class UserGrowthDO extends BaseEntity {

    private Long userId;
    private String ownerType;
    private Integer growthValue;
    private String levelCode;

}
