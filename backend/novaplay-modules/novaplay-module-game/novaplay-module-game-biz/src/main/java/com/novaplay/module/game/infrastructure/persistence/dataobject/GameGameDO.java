package com.novaplay.module.game.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * game_game data object (003 §5.3.2).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("game_game")
public class GameGameDO extends BaseEntity {

    private String gameCode;
    private String gameName;
    private String iconUrl;
    private String coverUrl;
    private String description;
    private Boolean isHot;
    private Boolean isNew;
    private Integer companionCount;
    private Long avgPrice;
    private Integer sortOrder;
    /** DRAFT / ENABLED / DISABLED / OFFLINE */
    private String status;
}
