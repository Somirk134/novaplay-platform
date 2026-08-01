package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_game")
public class CompanionGameDO extends BaseEntity {
    private Long companionId;
    private Long gameId;
    private String gameCode;
    private String gameName;
    private String status;
    private Boolean isPrimary;
    private LocalDateTime certifiedAt;
    private LocalDateTime expireAt;
    private Integer serviceCount;
}
