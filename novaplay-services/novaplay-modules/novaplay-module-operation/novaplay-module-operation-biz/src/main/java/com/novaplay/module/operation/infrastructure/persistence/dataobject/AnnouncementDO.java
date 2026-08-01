package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_announcement")
public class AnnouncementDO extends BaseEntity {
    private String title;
    private String content;
    private String category;
    private String status;
    private Boolean pinned;
    private Integer pinOrder;
    private java.time.LocalDateTime publishedAt;
    private java.time.LocalDateTime withdrawnAt;
    private Long readCount;
    private String coverUrl;
    private String extJson;
}
