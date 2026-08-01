package com.novaplay.module.search.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("search_history")
public class SearchHistoryDO extends BaseEntity {
    private Long userId;
    private String keyword;
    private String keywordNormalized;
    private String searchType;
    private Integer searchCount;
    private java.time.LocalDateTime lastSearchedAt;
    private String clientType;
    private String extJson;
}
