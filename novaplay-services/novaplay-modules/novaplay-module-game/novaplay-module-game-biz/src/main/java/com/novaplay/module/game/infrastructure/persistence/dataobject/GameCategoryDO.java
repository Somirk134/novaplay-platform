package com.novaplay.module.game.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * game_category data object (003 §5.3.1).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("game_category")
public class GameCategoryDO extends BaseEntity {

    private String categoryCode;
    private String categoryName;
    private String iconUrl;
    private Integer sortOrder;
    /** ENABLED / DISABLED */
    private String status;
}
