package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_statistics")
public class CompanionStatisticsDO extends BaseEntity {
    private Long companionId;
    private BigDecimal avgRating;
    private Integer reviewCount;
    private Integer orderCount;
    private Integer completedOrderCount;
    private Long totalIncome;
    private Long monthIncome;
    private Integer creditScore;
    private BigDecimal responseRate;
    private Integer avgResponseSeconds;
    private BigDecimal completionRate;
    private BigDecimal refundRate;
    private Integer growthValue;
    private Integer companionLevel;
    private LocalDateTime lastOrderAt;
    private LocalDateTime statsUpdatedAt;
}
