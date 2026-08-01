package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_online_status")
public class CompanionOnlineStatusDO extends BaseEntity {
    private Long companionId;
    private String status;
    private String busyReason;
    private LocalDateTime lastHeartbeatAt;
    private LocalDateTime lastOnlineAt;
    private LocalDateTime lastOfflineAt;
    private String deviceType;
    private String clientIp;
}
