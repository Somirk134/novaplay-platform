package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_hero")
public class CompanionHeroDO extends BaseEntity {
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameHeroId;
    private String heroName;
    private String heroIconUrl;
    private Integer proficiency;
    private Boolean isPrimary;
    private Integer sortOrder;
}
