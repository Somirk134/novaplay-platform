package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_tag")
public class CompanionTagDO extends BaseEntity {
    private String tagCode;
    private String tagName;
    private String tagType;
    private String tagGroup;
    private String iconUrl;
    private Integer sortOrder;
    private String status;
}
