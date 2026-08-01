package com.novaplay.module.operation.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class AnnouncementTest {
    @Test
    @DisplayName("publish increments read path")
    void publishAndRead() {
        Announcement a = AnnouncementFactory.createDraft("title", "content", "SYSTEM", null);
        a.publish(LocalDateTime.now());
        a.recordRead();
        assertThat(a.getReadCount()).isEqualTo(1);
    }
}
