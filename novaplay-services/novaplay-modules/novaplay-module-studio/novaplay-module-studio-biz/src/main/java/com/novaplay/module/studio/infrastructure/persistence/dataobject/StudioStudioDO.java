package com.novaplay.module.studio.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("studio_studio")
public class StudioStudioDO extends BaseEntity {
    private Long ownerId;
    private String studioNo;
    private String studioName;
    private String logoUrl;
    private String intro;
    private String status;
    private Integer level;
    private Integer memberCount;
    private Long totalIncome;
    private BigDecimal avgRating;
    private Long auditTaskId;
}
