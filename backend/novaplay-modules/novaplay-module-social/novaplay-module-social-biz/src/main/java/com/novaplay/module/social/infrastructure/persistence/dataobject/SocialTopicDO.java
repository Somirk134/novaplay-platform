package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_topic")
public class SocialTopicDO extends BaseEntity {

    private String topicCode;
    private String name;
    private String description;
    private String coverUrl;
    private String status;
    private Integer hotFlag;
    private Integer sortOrder;
    private Long postCount;
    private Long heatScore;

}
