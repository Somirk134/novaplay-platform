package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_grab_record")
public class CompanionGrabRecordDO extends BaseEntity {
    private Long demandId;
    private Long companionId;
    private String status;
    private LocalDateTime grabbedAt;
    private Long quotePrice;
    private String quoteMessage;
}
