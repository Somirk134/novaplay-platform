package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_post")
public class SocialPostDO extends BaseEntity {

    private Long authorId;
    private String content;
    private String status;
    private String visibility;
    private String auditStatus;
    private Long auditTaskId;
    private java.time.LocalDateTime publishedAt;
    private Long gameId;
    private Long companionId;
    private Long studioId;
    private String coverUrl;
    private Long likeCount;
    private Long commentCount;
    private Long favoriteCount;
    private Long shareCount;
    private Long viewCount;
    private Integer isDraft;
    private String ipRegion;
    private String extJson;

}
