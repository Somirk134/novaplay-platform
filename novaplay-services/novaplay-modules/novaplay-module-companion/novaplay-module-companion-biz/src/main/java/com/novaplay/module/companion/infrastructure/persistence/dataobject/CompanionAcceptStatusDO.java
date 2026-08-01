package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_accept_status")
public class CompanionAcceptStatusDO extends BaseEntity {
    private Long companionId;
    private String acceptMode;
    private String acceptStatus;
    private Integer maxConcurrentOrders;
    private String autoAcceptGameIds;
    private String autoAcceptTimeRange;
    private LocalDateTime restUntil;
    private LocalDateTime lastAcceptAt;
    private Integer todayAcceptCount;
}
