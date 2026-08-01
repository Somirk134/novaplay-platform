package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.PricingType;
import com.novaplay.module.companion.domain.enums.ServiceStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CompanionServiceTest {

    @Test
    @DisplayName("create service in DRAFT")
    void create() {
        CompanionService service = CompanionService.create(1L, 10L, 100L, "S001", "上分陪玩");
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.DRAFT);
    }

    @Test
    @DisplayName("publish and unpublish")
    void publish() {
        CompanionService service = CompanionService.create(1L, 10L, 100L, "S001", "上分陪玩");
        service.publish(LocalDateTime.now());
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.ON_SHELF);
        service.unpublish(LocalDateTime.now());
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.OFF_SHELF);
    }

    @Test
    @DisplayName("add price to service")
    void price() {
        CompanionService service = CompanionService.create(1L, 10L, 100L, "S001", "上分陪玩");
        service.addPrice(ServicePrice.create(1L, 1L, PricingType.PER_GAME, 5000L, "按局"));
        assertThat(service.prices()).hasSize(1);
        assertThat(service.prices().get(0).getUnitPrice()).isEqualTo(5000L);
    }
}
