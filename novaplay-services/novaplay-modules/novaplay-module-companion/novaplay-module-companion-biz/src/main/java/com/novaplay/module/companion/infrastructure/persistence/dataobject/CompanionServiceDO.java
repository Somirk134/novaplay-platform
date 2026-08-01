package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_service")
public class CompanionServiceDO extends BaseEntity {
    private Long companionId;
    private Long companionGameId;
    private Long gameId;
    private String serviceNo;
    private String serviceTitle;
    private String serviceDesc;
    private String coverUrl;
    private String status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime onShelfAt;
    private LocalDateTime offShelfAt;
    private Integer sortOrder;
    private String extJson;
}
