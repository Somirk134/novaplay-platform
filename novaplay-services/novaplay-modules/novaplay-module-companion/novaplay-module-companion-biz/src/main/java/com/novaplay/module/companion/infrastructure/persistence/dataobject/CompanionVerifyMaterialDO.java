package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("companion_verify_material")
public class CompanionVerifyMaterialDO extends BaseEntity {
    private String bizType;
    private Long bizId;
    private String materialType;
    private Long ossFileId;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private Integer sortOrder;
    private String auditStatus;
    private String aiAuditResult;
}
