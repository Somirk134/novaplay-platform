package com.novaplay.module.companion.application.command;

import lombok.Data;

import java.util.List;

@Data
public class UpdatePricesCommand {
    private Long companionId;
    private Long serviceId;
    private List<PriceItem> prices;

    @Data
    public static class PriceItem {
        private String pricingType;
        private String pricingLabel;
        private Long unitPrice;
        private Long packagePrice;
        private Integer minQuantity;
        private Integer maxQuantity;
        private Integer periodMinutes;
        private Boolean defaultPrice;
    }
}
