package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_follow")
public class SocialFollowDO extends BaseEntity {

    private Long followerId;
    private String followType;
    private Long followTargetId;
    private Integer isMutual;
    private java.time.LocalDateTime followedAt;

}
