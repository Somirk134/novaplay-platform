package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_favorite")
public class SocialFavoriteDO extends BaseEntity {

    private Long userId;
    private Long postId;
    private java.time.LocalDateTime favoritedAt;

}
