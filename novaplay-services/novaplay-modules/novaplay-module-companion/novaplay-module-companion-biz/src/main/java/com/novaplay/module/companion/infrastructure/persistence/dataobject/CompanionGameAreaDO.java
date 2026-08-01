package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_game_area")
public class CompanionGameAreaDO extends BaseEntity {
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameAreaId;
    private String areaCode;
    private String areaName;
    private String status;
}
