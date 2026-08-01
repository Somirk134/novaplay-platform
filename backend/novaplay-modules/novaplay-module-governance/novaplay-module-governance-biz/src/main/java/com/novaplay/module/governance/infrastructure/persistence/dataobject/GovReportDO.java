package com.novaplay.module.governance.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gov_report")
public class GovReportDO extends BaseEntity {
    private Long reporterId;
    private String targetType;
    private Long targetId;
    private String reportType;
    private String reason;
    private String status;
    private String result;
    private java.time.LocalDateTime closedAt;
    private Long operatorId;
    private String extJson;
}
