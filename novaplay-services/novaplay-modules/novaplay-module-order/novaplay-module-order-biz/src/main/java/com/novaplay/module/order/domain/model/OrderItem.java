package com.novaplay.module.order.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderItem {

    private Long id;
    private Long orderId;
    private Long serviceId;
    private String serviceTitle;
    private Long gameId;
    private String gameName;
    private String pricingType;
    private Integer quantity;
    private Long unitPrice;
    private Long subtotalAmount;

    public static OrderItem create(Long serviceId, String serviceTitle, Long gameId, String gameName,
                                   String pricingType, int quantity, long unitPrice) {
        long subtotal = unitPrice * quantity;
        return OrderItem.builder()
                .serviceId(serviceId)
                .serviceTitle(serviceTitle)
                .gameId(gameId)
                .gameName(gameName)
                .pricingType(pricingType)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .subtotalAmount(subtotal)
                .build();
    }
}
