package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_home_module")
public class HomeModuleDO extends BaseEntity {
    private Long configId;
    private String moduleCode;
    private String moduleType;
    private String title;
    private Integer sortOrder;
    private Boolean visible;
    private String moduleJson;
}
