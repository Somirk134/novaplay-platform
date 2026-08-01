package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_recommend_item")
public class RecommendItemDO extends BaseEntity {
    private Long slotId;
    private String targetType;
    private Long targetId;
    private String title;
    private String coverUrl;
    private Integer sortOrder;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
    private String extJson;
}
