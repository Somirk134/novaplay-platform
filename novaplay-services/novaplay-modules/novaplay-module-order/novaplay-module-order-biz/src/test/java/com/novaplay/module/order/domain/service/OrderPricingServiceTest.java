package com.novaplay.module.order.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class OrderPricingServiceTest {

    @Test
    @DisplayName("default platform fee rate is 0.1000")
    void defaultRate() {
        assertThat(OrderPricingService.DEFAULT_PLATFORM_FEE_RATE)
                .isEqualByComparingTo(new BigDecimal("0.1000"));
    }

    @Test
    @DisplayName("calculate pricing with platform fee")
    void calculate() {
        OrderPricingService.PricingResult result = OrderPricingService.calculate(2, 1000L, 100L, 50L);
        assertThat(result.totalAmount()).isEqualTo(2000L);
        assertThat(result.payAmount()).isEqualTo(1850L);
        assertThat(result.platformFee()).isEqualTo(185L);
        assertThat(result.companionIncome()).isEqualTo(1665L);
    }

    @Test
    @DisplayName("zero amount yields zero fees")
    void zeroAmount() {
        OrderPricingService.PricingResult result = OrderPricingService.calculate(1, 0L, 0L, 0L);
        assertThat(result.payAmount()).isZero();
        assertThat(result.platformFee()).isZero();
    }
}
