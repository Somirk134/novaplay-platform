package com.novaplay.module.user.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.DeactivateStatus;
import com.novaplay.module.user.domain.enums.RealNameStatus;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.model.vo.IdCardNo;
import com.novaplay.module.user.domain.model.vo.RealName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * State machines of the two apply aggregates: real-name verification
 * (PENDING -> APPROVED/REJECTED) and deactivation (COOLING -> CANCELLED
 * / COMPLETED with the 7-day cooling window).
 */
class ApplyAggregatesTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 7, 1, 12, 0);

    @Nested
    class RealNameApplyTest {

        private RealNameApply pendingApply() {
            return RealNameApply.submit(1L, RealName.of("张三"), IdCardNo.of("11010519491231002X"));
        }

        @Test
        @DisplayName("submit starts PENDING and keeps the applicant data")
        void submit_startsPending() {
            RealNameApply apply = pendingApply();
            assertThat(apply.getStatus()).isEqualTo(RealNameStatus.PENDING);
            assertThat(apply.isPending()).isTrue();
            assertThat(apply.getUserId()).isEqualTo(1L);
            assertThat(apply.getRealName().value()).isEqualTo("张三");
        }

        @Test
        @DisplayName("approve stamps the time and clears any reject reason")
        void approve_transitions() {
            RealNameApply apply = pendingApply();
            apply.approve(NOW);
            assertThat(apply.getStatus()).isEqualTo(RealNameStatus.APPROVED);
            assertThat(apply.getApprovedAt()).isEqualTo(NOW);
            assertThat(apply.getRejectReason()).isNull();
        }

        @Test
        @DisplayName("reject keeps the reason (驳回原因)")
        void reject_keepsReason() {
            RealNameApply apply = pendingApply();
            apply.reject("信息不一致");
            assertThat(apply.getStatus()).isEqualTo(RealNameStatus.REJECTED);
            assertThat(apply.getRejectReason()).isEqualTo("信息不一致");
        }

        @Test
        @DisplayName("audit transitions on a non-pending apply are refused")
        void audit_onNonPending_refused() {
            RealNameApply apply = pendingApply();
            apply.approve(NOW);
            BusinessException ex = assertThrows(BusinessException.class, () -> apply.reject("x"));
            assertThat(ex.getCode()).isEqualTo(UserErrorCode.REAL_NAME_APPLY_NOT_PENDING.getCode());
        }
    }

    @Nested
    class DeactivateApplyTest {

        @Test
        @DisplayName("submit opens a 7-day cooling window")
        void submit_opensCooling() {
            DeactivateApply apply = DeactivateApply.submit(1L, "不想玩了", NOW);
            assertThat(apply.getStatus()).isEqualTo(DeactivateStatus.COOLING);
            assertThat(apply.isOngoing()).isTrue();
            assertThat(apply.getCoolingEndAt()).isEqualTo(NOW.plusDays(DeactivateApply.COOLING_DAYS));
        }

        @Test
        @DisplayName("cancel works while ongoing, then becomes final")
        void cancel_whileOngoing() {
            DeactivateApply apply = DeactivateApply.submit(1L, null, NOW);
            apply.cancel();
            assertThat(apply.getStatus()).isEqualTo(DeactivateStatus.CANCELLED);

            BusinessException ex = assertThrows(BusinessException.class, apply::cancel);
            assertThat(ex.getCode()).isEqualTo(UserErrorCode.DEACTIVATE_APPLY_NOT_CANCELABLE.getCode());
        }

        @Test
        @DisplayName("complete before the cooling end is refused")
        void complete_beforeCooling_refused() {
            DeactivateApply apply = DeactivateApply.submit(1L, null, NOW);
            BusinessException ex = assertThrows(BusinessException.class,
                    () -> apply.complete(NOW.plusDays(3)));
            assertThat(ex.getCode()).isEqualTo(UserErrorCode.DEACTIVATE_COOLING_NOT_ENDED.getCode());
        }

        @Test
        @DisplayName("complete after the cooling end stamps 注销时间")
        void complete_afterCooling() {
            DeactivateApply apply = DeactivateApply.submit(1L, null, NOW);
            LocalDateTime after = NOW.plusDays(DeactivateApply.COOLING_DAYS);
            apply.complete(after);
            assertThat(apply.getStatus()).isEqualTo(DeactivateStatus.COMPLETED);
            assertThat(apply.getCompletedAt()).isEqualTo(after);
        }
    }
}
