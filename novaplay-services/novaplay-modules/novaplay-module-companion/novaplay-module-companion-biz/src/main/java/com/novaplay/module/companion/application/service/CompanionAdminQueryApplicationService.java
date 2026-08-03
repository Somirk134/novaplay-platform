package com.novaplay.module.companion.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.dto.CompanionApplyDetailDTO;
import com.novaplay.module.companion.application.dto.CompanionApplyListItemDTO;
import com.novaplay.module.companion.application.dto.CompanionApplySearchResultDTO;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.model.VerifyMaterial;
import com.novaplay.module.companion.domain.repository.CompanionApplyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanionAdminQueryApplicationService {

    private final CompanionApplyRepository applyRepository;

    public CompanionApplySearchResultDTO search(String status, Long userId, String applyNo, int page, int size) {
        ApplyStatus applyStatus = status == null || status.isBlank() ? null : ApplyStatus.valueOf(status);
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        var applies = applyRepository.search(applyStatus, userId, applyNo, safePage * safeSize, safeSize);
        return CompanionApplySearchResultDTO.builder()
                .total(applyRepository.count(applyStatus, userId, applyNo))
                .items(applies.stream().map(this::toListItem).toList())
                .build();
    }

    public CompanionApplyDetailDTO getDetail(Long applyId) {
        CompanionApply apply = applyRepository.findById(applyId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.APPLY_NOT_FOUND));
        return CompanionApplyDetailDTO.builder()
                .applyId(apply.getId())
                .applyNo(apply.getApplyNo())
                .userId(apply.getUserId())
                .companionId(apply.getCompanionId())
                .applyReason(apply.getApplyReason())
                .realNameVerified(apply.isRealNameVerified())
                .status(apply.getStatus().name())
                .rejectReason(apply.getRejectReason())
                .approvedAt(apply.getApprovedAt())
                .rejectedAt(apply.getRejectedAt())
                .materials(apply.materials().stream().map(this::toMaterial).toList())
                .build();
    }

    private CompanionApplyListItemDTO toListItem(CompanionApply apply) {
        return CompanionApplyListItemDTO.builder()
                .applyId(apply.getId())
                .applyNo(apply.getApplyNo())
                .userId(apply.getUserId())
                .companionId(apply.getCompanionId())
                .applyReason(apply.getApplyReason())
                .realNameVerified(apply.isRealNameVerified())
                .status(apply.getStatus().name())
                .rejectReason(apply.getRejectReason())
                .materialCount(apply.materials().size())
                .build();
    }

    private CompanionApplyDetailDTO.MaterialDTO toMaterial(VerifyMaterial material) {
        return CompanionApplyDetailDTO.MaterialDTO.builder()
                .materialId(material.getId())
                .materialType(material.getMaterialType().name())
                .fileUrl(material.getFileUrl())
                .fileName(material.getFileName())
                .fileSize(material.getFileSize())
                .auditStatus(material.getAuditStatus().name())
                .build();
    }
}
