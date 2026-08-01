package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_announcement_read")
public class AnnouncementReadDO extends BaseEntity {
    private Long announcementId;
    private Long userId;
    private java.time.LocalDateTime readAt;
}
