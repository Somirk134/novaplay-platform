package com.novaplay.module.governance.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gov_report_evidence")
public class GovReportEvidenceDO extends BaseEntity {
    private Long reportId;
    private Long ossFileId;
    private Integer sortOrder;
}
