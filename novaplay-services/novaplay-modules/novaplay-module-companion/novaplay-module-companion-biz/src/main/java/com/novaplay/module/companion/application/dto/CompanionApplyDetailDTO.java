package com.novaplay.module.companion.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CompanionApplyDetailDTO {
    private Long applyId;
    private String applyNo;
    private Long userId;
    private Long companionId;
    private String applyReason;
    private boolean realNameVerified;
    private String status;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    private List<MaterialDTO> materials;

    @Data
    @Builder
    public static class MaterialDTO {
        private Long materialId;
        private String materialType;
        private String fileUrl;
        private String fileName;
        private Long fileSize;
        private String auditStatus;
    }
}
