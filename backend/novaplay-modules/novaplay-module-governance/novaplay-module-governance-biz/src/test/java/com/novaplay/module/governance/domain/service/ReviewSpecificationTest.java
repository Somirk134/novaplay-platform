package com.novaplay.module.governance.domain.service;

import com.novaplay.module.governance.domain.enums.ReviewStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReviewSpecificationTest {

    @Test
    @DisplayName("visibility and ownership rules")
    void rules() {
        assertThat(ReviewSpecification.isPubliclyVisible(ReviewStatus.APPROVED)).isTrue();
        assertThat(ReviewSpecification.isPubliclyVisible(ReviewStatus.PENDING)).isFalse();
        assertThat(ReviewSpecification.isModifiable(ReviewStatus.PENDING)).isTrue();
        assertThat(ReviewSpecification.isModifiable(ReviewStatus.APPROVED)).isFalse();
        assertThat(ReviewSpecification.isOwnedByUser(10L, 10L)).isTrue();
        assertThat(ReviewSpecification.isOwnedByUser(10L, 11L)).isFalse();
    }
}
