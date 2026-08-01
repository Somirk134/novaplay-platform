package com.novaplay.module.search.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("search_tag")
public class SearchTagDO extends BaseEntity {
    private String tagCode;
    private String tagName;
    private String tagGroup;
    private String iconUrl;
    private String color;
    private Integer sortOrder;
    private String source;
    private String status;
    private String description;
    private String extJson;
}
