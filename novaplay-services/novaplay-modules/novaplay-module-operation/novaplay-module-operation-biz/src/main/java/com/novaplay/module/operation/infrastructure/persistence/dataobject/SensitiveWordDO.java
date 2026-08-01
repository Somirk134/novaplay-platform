package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_sensitive_word")
public class SensitiveWordDO extends BaseEntity {
    private String word;
    private String wordNormalized;
    private String category;
    private String level;
    private String status;
    private String source;
    private String extJson;
}
