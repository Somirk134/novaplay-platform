package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.PriceStatus;
import com.novaplay.module.companion.domain.enums.PricingType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ServicePrice {

    private Long id;
    private Long serviceId;
    private Long companionId;
    private PricingType pricingType;
    private String pricingLabel;
    private long unitPrice;
    private Long packagePrice;
    private int minQuantity;
    private Integer maxQuantity;
    private Integer periodMinutes;
    private boolean defaultPrice;
    private PriceStatus status;

    public static ServicePrice create(Long serviceId, Long companionId, PricingType type,
                                      long unitPrice, String label) {
        return ServicePrice.builder()
                .serviceId(serviceId)
                .companionId(companionId)
                .pricingType(type)
                .pricingLabel(label)
                .unitPrice(unitPrice)
                .minQuantity(1)
                .defaultPrice(false)
                .status(PriceStatus.ENABLED)
                .build();
    }
}
