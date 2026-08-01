package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_banner")
public class BannerDO extends BaseEntity {
    private String slotCode;
    private String title;
    private String imageUrl;
    private String linkType;
    private String linkValue;
    private Integer sortOrder;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
    private String extJson;
}
