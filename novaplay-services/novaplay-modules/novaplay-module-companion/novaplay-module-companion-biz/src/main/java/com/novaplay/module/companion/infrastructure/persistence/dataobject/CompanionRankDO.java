package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_rank")
public class CompanionRankDO extends BaseEntity {
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameRankId;
    private String rankName;
    private String rankLevel;
    private Integer rankScore;
    private String rankIconUrl;
    private Boolean isCurrent;
    private LocalDateTime verifiedAt;
}
