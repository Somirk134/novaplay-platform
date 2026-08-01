package com.novaplay.module.studio.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("studio_apply")
public class StudioApplyDO extends BaseEntity {
    private Long userId;
    private Long studioId;
    private String applyNo;
    private String applyReason;
    private String status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
}
