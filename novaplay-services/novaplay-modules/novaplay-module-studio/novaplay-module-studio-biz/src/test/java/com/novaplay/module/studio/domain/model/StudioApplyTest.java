package com.novaplay.module.studio.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.domain.enums.ApplyStatus;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudioApplyTest {

    @Test
    @DisplayName("submit creates pending apply")
    void submit() {
        StudioApply apply = StudioApply.submit(1L, "S001", "工作室", "申请开通");
        assertThat(apply.getStatus()).isEqualTo(ApplyStatus.PENDING);
        assertThat(apply.getStudioName()).isEqualTo("工作室");
    }

    @Test
    @DisplayName("approve transitions to approved")
    void approve() {
        StudioApply apply = StudioApply.submit(1L, "S001", "工作室", "理由");
        apply.approve(10L, LocalDateTime.now());
        assertThat(apply.getStatus()).isEqualTo(ApplyStatus.APPROVED);
        assertThat(apply.getStudioId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("reject on non-pending throws")
    void rejectInvalid() {
        StudioApply apply = StudioApply.submit(1L, "S001", "工作室", "理由");
        apply.approve(10L, LocalDateTime.now());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> apply.reject("no", LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(StudioErrorCode.APPLY_NOT_PENDING.getCode());
    }
}
