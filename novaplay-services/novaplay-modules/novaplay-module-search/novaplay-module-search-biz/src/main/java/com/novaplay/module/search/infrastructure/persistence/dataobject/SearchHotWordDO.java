package com.novaplay.module.search.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("search_hot_word")
public class SearchHotWordDO extends BaseEntity {
    private String keyword;
    private String keywordNormalized;
    private String searchType;
    private Long hotScore;
    private Long searchCount;
    private Long clickCount;
    private java.math.BigDecimal ctr;
    private Integer rankNo;
    private String source;
    private Boolean pinned;
    private String status;
    private java.time.LocalDateTime lastSearchedAt;
}
