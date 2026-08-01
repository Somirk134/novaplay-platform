package com.novaplay.module.governance.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gov_review")
public class GovReviewDO extends BaseEntity {
    private Long orderId;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private java.math.BigDecimal overallScore;
    private String content;
    private String status;
    private Boolean isAnonymous;
    private java.time.LocalDateTime appendTime;
    private Integer likeCount;
    private Integer imageCount;
    private Boolean isDefault;
    private Long auditTaskId;
    private String rejectReason;
    private java.time.LocalDateTime approvedAt;
    private java.time.LocalDateTime hiddenAt;
    private String hiddenReason;
    private String extJson;
}
