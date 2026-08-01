package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_post_comment")
public class SocialPostCommentDO extends BaseEntity {

    private Long postId;
    private Long userId;
    private String content;
    private Long parentId;
    private Long rootId;
    private Long replyToUserId;
    private String status;
    private Long likeCount;
    private Long replyCount;
    private String ipRegion;

}
