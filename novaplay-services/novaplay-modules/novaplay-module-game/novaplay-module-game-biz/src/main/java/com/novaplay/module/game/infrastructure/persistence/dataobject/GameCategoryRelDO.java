package com.novaplay.module.game.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * game_category_rel data object (003 §5.3.3).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("game_category_rel")
public class GameCategoryRelDO extends BaseEntity {

    private Long gameId;
    private Long categoryId;
}
