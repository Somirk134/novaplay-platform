package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionApply {

    private Long id;
    private Long userId;
    private Long companionId;
    private String applyNo;
    private String applyReason;
    private boolean realNameVerified;
    private ApplyStatus status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    @Builder.Default
    private List<VerifyMaterial> materials = new ArrayList<>();

    public static CompanionApply submit(Long userId, String applyNo, String reason, boolean realNameVerified) {
        return CompanionApply.builder()
                .userId(userId)
                .applyNo(applyNo)
                .applyReason(reason)
                .realNameVerified(realNameVerified)
                .status(ApplyStatus.PENDING)
                .materials(new ArrayList<>())
                .build();
    }

    public void addMaterial(VerifyMaterial material) {
        materials.add(material);
    }

    public List<VerifyMaterial> materials() {
        return Collections.unmodifiableList(materials);
    }

    public void assertPending() {
        if (status != ApplyStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.APPLY_NOT_PENDING);
        }
    }

    public void approve(Long companionId, LocalDateTime at) {
        assertPending();
        this.status = ApplyStatus.APPROVED;
        this.companionId = companionId;
        this.approvedAt = at;
        this.rejectReason = null;
    }

    public void reject(String reason, LocalDateTime at) {
        assertPending();
        this.status = ApplyStatus.REJECTED;
        this.rejectReason = reason;
        this.rejectedAt = at;
    }

    public void cancel() {
        assertPending();
        this.status = ApplyStatus.CANCELLED;
    }

    public boolean isPending() {
        return status == ApplyStatus.PENDING;
    }
}
