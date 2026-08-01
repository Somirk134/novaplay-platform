package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_post_like")
public class SocialPostLikeDO extends BaseEntity {

    private Long userId;
    private String targetType;
    private Long targetId;
    private Integer status;

}
