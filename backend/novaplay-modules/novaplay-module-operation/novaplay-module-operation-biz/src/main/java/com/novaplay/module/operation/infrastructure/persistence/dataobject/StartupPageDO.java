package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_startup_page")
public class StartupPageDO extends BaseEntity {
    private String platform;
    private String title;
    private String mediaUrl;
    private String mediaType;
    private Integer displaySeconds;
    private Integer skipSeconds;
    private String linkType;
    private String linkValue;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
    private Integer sortOrder;
    private String extJson;
}
