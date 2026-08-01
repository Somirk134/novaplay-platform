package com.novaplay.module.studio.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("studio_member")
public class StudioMemberDO extends BaseEntity {
    private Long studioId;
    private Long companionId;
    private Long userId;
    private String role;
    private Integer shareRatio;
    private String status;
    private LocalDateTime joinedAt;
}
