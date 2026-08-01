package com.novaplay.module.governance.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.DimensionCode;
import com.novaplay.module.governance.domain.enums.ReviewErrorCode;
import com.novaplay.module.governance.domain.enums.ReviewStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReviewTest {

    private Review pendingReview() {
        LocalDateTime now = LocalDateTime.now();
        return Review.create(1L, 10L, 20L, null, BigDecimal.valueOf(5.0), "很好",
                false, List.of(ReviewDimension.builder()
                        .dimensionCode(DimensionCode.SERVICE).score(BigDecimal.valueOf(5)).build()),
                List.of(ReviewTag.builder().tagCode("TECH_GOOD").build()),
                List.of(), now);
    }

    @Test
    @DisplayName("create defaults to PENDING")
    void create_defaults() {
        Review review = pendingReview();
        assertThat(review.getStatus()).isEqualTo(ReviewStatus.PENDING);
        assertThat(review.getLikeCount()).isZero();
    }

    @Test
    @DisplayName("approve transitions to APPROVED")
    void approve() {
        Review review = pendingReview();
        LocalDateTime now = LocalDateTime.now();
        review.approve(now);
        assertThat(review.getStatus()).isEqualTo(ReviewStatus.APPROVED);
        assertThat(review.getApprovedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("reject transitions to REJECTED")
    void reject() {
        Review review = pendingReview();
        review.reject("内容违规");
        assertThat(review.getStatus()).isEqualTo(ReviewStatus.REJECTED);
    }

    @Test
    @DisplayName("hide and restore lifecycle")
    void hideRestore() {
        Review review = pendingReview();
        LocalDateTime now = LocalDateTime.now();
        review.approve(now);
        review.hide(1L, "风控", now);
        assertThat(review.getStatus()).isEqualTo(ReviewStatus.HIDDEN);
        review.restore();
        assertThat(review.getStatus()).isEqualTo(ReviewStatus.APPROVED);
    }

    @Test
    @DisplayName("append only when APPROVED")
    void append() {
        Review review = pendingReview();
        LocalDateTime now = LocalDateTime.now();
        review.approve(now);
        review.append("追评内容", now);
        assertThat(review.getAppendTime()).isEqualTo(now);
        assertThat(review.getAppend()).isNotNull();
    }

    @Test
    @DisplayName("invalid append throws")
    void invalidAppend() {
        Review review = pendingReview();
        BusinessException ex = assertThrows(BusinessException.class,
                () -> review.append("追评", LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(ReviewErrorCode.INVALID_REVIEW_STATUS.getCode());
    }

    @Test
    @DisplayName("delete transitions to DELETED")
    void delete() {
        Review review = pendingReview();
        review.delete();
        assertThat(review.getStatus()).isEqualTo(ReviewStatus.DELETED);
    }

    @Test
    @DisplayName("like count increments")
    void likeCount() {
        Review review = pendingReview();
        review.incrementLike();
        review.incrementLike();
        assertThat(review.getLikeCount()).isEqualTo(2);
        review.decrementLike();
        assertThat(review.getLikeCount()).isEqualTo(1);
    }
}
