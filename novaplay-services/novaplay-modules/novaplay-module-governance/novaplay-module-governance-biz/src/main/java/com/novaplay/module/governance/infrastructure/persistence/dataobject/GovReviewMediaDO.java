package com.novaplay.module.governance.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gov_review_media")
public class GovReviewMediaDO extends BaseEntity {
    private Long reviewId;
    private String mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String thumbUrl;
    private Integer durationSec;
    private Integer sortOrder;
}
