package com.novaplay.module.user.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * user_deactivate_apply data object (003 §5.2).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_deactivate_apply")
public class UserDeactivateApplyDO extends BaseEntity {

    private Long userId;
    /** PENDING / COOLING / CANCELLED / COMPLETED. */
    private String status;
    private String reason;
    private LocalDateTime coolingEndAt;
    private LocalDateTime completedAt;
}
