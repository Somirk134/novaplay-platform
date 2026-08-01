package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_post_media")
public class SocialPostMediaDO extends BaseEntity {

    private Long postId;
    private String mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String coverUrl;
    private Integer width;
    private Integer height;
    private Integer durationMs;
    private Integer sortOrder;
    private String auditStatus;

}
