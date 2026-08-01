package com.novaplay.module.order.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class OrderPricingService {

    public static final BigDecimal DEFAULT_PLATFORM_FEE_RATE = new BigDecimal("0.1000");

    private OrderPricingService() {
    }

    public static PricingResult calculate(int quantity, long unitPrice,
                                          long discountAmount, long pointDeductAmount) {
        long totalAmount = unitPrice * (long) quantity;
        long payAmount = Math.max(0L, totalAmount - discountAmount - pointDeductAmount);
        long platformFee = calculateFee(payAmount, DEFAULT_PLATFORM_FEE_RATE);
        long studioFee = 0L;
        long companionIncome = Math.max(0L, payAmount - platformFee - studioFee);
        return new PricingResult(totalAmount, payAmount, platformFee, studioFee, companionIncome);
    }

    public static long calculateFee(long amount, BigDecimal rate) {
        if (amount <= 0) {
            return 0L;
        }
        return rate.multiply(BigDecimal.valueOf(amount))
                .setScale(0, RoundingMode.HALF_UP)
                .longValue();
    }

    public record PricingResult(long totalAmount, long payAmount, long platformFee,
                                long studioFee, long companionIncome) {
    }
}
