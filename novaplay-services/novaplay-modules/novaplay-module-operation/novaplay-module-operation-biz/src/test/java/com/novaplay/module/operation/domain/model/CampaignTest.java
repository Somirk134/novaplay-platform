package com.novaplay.module.operation.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class CampaignTest {
    @Test
    @DisplayName("join increases participant count")
    void join() {
        Campaign c = CampaignFactory.create("C1", "title", "desc", "CUSTOM", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        c.join(100L, "APP", LocalDateTime.now());
        assertThat(c.getParticipantCount()).isEqualTo(1);
    }
}
