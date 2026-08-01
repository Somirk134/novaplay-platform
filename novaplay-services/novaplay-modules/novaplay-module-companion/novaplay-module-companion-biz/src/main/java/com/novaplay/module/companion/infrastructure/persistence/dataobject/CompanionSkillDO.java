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
@TableName("companion_skill")
public class CompanionSkillDO extends BaseEntity {
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private BigDecimal winRate;
    private Integer totalGames;
    private Integer mvpCount;
    private String specialtyDesc;
    private String status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime expireAt;
}
