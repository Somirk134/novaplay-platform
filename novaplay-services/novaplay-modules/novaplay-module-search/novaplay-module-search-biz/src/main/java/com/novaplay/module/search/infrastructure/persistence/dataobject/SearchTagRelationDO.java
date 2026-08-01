package com.novaplay.module.search.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("search_tag_relation")
public class SearchTagRelationDO extends BaseEntity {
    private Long tagId;
    private String targetType;
    private Long targetId;
    private String tagSource;
    private Integer weight;
}
