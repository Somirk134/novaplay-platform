package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_home_configuration")
public class HomeConfigurationDO extends BaseEntity {
    private String channel;
    private String configName;
    private String status;
    private String tabConfigJson;
    private String feedConfigJson;
    private String decorationJson;
    private java.time.LocalDateTime publishedAt;
    private String extJson;
}
