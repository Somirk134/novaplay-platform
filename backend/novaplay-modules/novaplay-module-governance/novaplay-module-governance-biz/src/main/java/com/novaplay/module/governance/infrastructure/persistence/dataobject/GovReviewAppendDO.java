package com.novaplay.module.governance.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gov_review_append")
public class GovReviewAppendDO extends BaseEntity {
    private Long reviewId;
    private String content;
    private java.time.LocalDateTime appendAt;
}
