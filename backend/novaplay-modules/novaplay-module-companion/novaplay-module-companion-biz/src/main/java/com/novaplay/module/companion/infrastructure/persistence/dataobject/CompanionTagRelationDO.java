package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_tag_relation")
public class CompanionTagRelationDO extends BaseEntity {
    private String targetType;
    private Long targetId;
    private Long tagId;
    private Long companionId;
    private String source;
}
