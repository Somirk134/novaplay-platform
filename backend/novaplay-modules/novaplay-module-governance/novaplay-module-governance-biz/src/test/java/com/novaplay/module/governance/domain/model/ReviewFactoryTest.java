package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.ReviewStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReviewFactoryTest {

    @Test
    @DisplayName("createPending delegates to Review.create")
    void createPending() {
        LocalDateTime now = LocalDateTime.now();
        Review review = ReviewFactory.createPending(1L, 10L, 20L, null,
                BigDecimal.valueOf(5), "很好", false, List.of(), List.of(), List.of(), now);
        assertThat(review.getStatus()).isEqualTo(ReviewStatus.PENDING);
        assertThat(review.getOrderId()).isEqualTo(1L);
    }
}
