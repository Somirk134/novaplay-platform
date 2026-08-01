package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_apply")
public class CompanionApplyDO extends BaseEntity {
    private Long userId;
    private Long companionId;
    private String applyNo;
    private String applyReason;
    private Boolean realNameVerified;
    private String status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
}
