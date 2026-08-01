package com.novaplay.module.governance.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gov_review_reply")
public class GovReviewReplyDO extends BaseEntity {
    private Long reviewId;
    private Long companionId;
    private Long replierId;
    private String replyType;
    private String replyStatus;
    private String content;
}
