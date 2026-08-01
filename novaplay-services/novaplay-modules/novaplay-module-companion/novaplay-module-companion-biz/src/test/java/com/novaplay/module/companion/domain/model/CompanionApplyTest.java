package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.MaterialBizType;
import com.novaplay.module.companion.domain.enums.MaterialType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanionApplyTest {

    @Test
    @DisplayName("submit creates PENDING apply")
    void submit() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", "想加入", true);
        assertThat(apply.getStatus()).isEqualTo(ApplyStatus.PENDING);
        assertThat(apply.isRealNameVerified()).isTrue();
    }

    @Test
    @DisplayName("approve links companion")
    void approve() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", null, true);
        apply.approve(99L, LocalDateTime.now());
        assertThat(apply.getStatus()).isEqualTo(ApplyStatus.APPROVED);
        assertThat(apply.getCompanionId()).isEqualTo(99L);
    }

    @Test
    @DisplayName("reject with reason")
    void reject() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", null, true);
        apply.reject("材料不全", LocalDateTime.now());
        assertThat(apply.getStatus()).isEqualTo(ApplyStatus.REJECTED);
        assertThat(apply.getRejectReason()).isEqualTo("材料不全");
    }

    @Test
    @DisplayName("add verify material")
    void materials() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", null, true);
        apply.addMaterial(VerifyMaterial.create(MaterialBizType.APPLY, 1L,
                MaterialType.AUDIO, 1L, "https://voice.mp3"));
        assertThat(apply.materials()).hasSize(1);
    }

    @Test
    @DisplayName("cancel only from PENDING")
    void cancelNotPending() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", null, true);
        apply.approve(1L, LocalDateTime.now());
        BusinessException ex = assertThrows(BusinessException.class, apply::cancel);
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.APPLY_NOT_PENDING.getCode());
    }
}
