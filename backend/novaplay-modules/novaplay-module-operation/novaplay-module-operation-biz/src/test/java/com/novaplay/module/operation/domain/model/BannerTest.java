package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.BannerStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BannerTest {
    @Test
    @DisplayName("publish sets ONLINE status")
    void publish() {
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        banner.publish();
        assertThat(banner.getStatus()).isEqualTo(BannerStatus.ONLINE);
    }

    @Test
    @DisplayName("double publish throws")
    void doublePublish() {
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        banner.publish();
        assertThrows(BusinessException.class, banner::publish);
    }
}
