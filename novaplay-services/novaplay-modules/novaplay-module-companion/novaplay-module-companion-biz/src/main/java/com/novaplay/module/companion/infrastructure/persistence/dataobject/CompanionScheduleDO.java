package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_schedule")
public class CompanionScheduleDO extends BaseEntity {
    private Long companionId;
    private String scheduleName;
    private String scheduleType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private String timezone;
    private String status;
}
