package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_feed_projection")
public class SocialFeedProjectionDO extends BaseEntity {

    private String feedType;
    private Long ownerId;
    private Long postId;
    private Long authorId;
    private Long score;
    private java.time.LocalDateTime publishedAt;
    private String extJson;

}
