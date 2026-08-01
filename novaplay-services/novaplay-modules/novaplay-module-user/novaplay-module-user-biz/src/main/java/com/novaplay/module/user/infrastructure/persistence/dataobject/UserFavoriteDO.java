package com.novaplay.module.user.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * user_favorite data object (003 §5.2), uk(user_id, companion_id,
 * deleted).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_favorite")
public class UserFavoriteDO extends BaseEntity {

    private Long userId;
    private Long companionId;
}
