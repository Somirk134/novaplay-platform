package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.MaterialAuditStatus;
import com.novaplay.module.companion.domain.enums.MaterialBizType;
import com.novaplay.module.companion.domain.enums.MaterialType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class VerifyMaterial {

    private Long id;
    private MaterialBizType bizType;
    private Long bizId;
    private MaterialType materialType;
    private Long ossFileId;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private int sortOrder;
    private MaterialAuditStatus auditStatus;

    public static VerifyMaterial create(MaterialBizType bizType, Long bizId, MaterialType type,
                                        Long ossFileId, String fileUrl) {
        return VerifyMaterial.builder()
                .bizType(bizType)
                .bizId(bizId)
                .materialType(type)
                .ossFileId(ossFileId)
                .fileUrl(fileUrl)
                .sortOrder(0)
                .auditStatus(MaterialAuditStatus.PENDING)
                .build();
    }
}
