package com.novaplay.module.order.domain.model;

import com.novaplay.module.order.domain.enums.FulfillType;
import com.novaplay.module.order.domain.enums.OperatorType;
import com.novaplay.module.order.domain.enums.OrderStatus;
import com.novaplay.module.order.domain.model.vo.OrderNo;
import com.novaplay.module.order.domain.model.vo.OrderSnapshot;
import com.novaplay.module.order.domain.service.OrderPricingService;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class OrderFactory {

  public static final Duration PAYMENT_EXPIRE = Duration.ofMinutes(15);
  public static final Duration ACCEPT_EXPIRE = Duration.ofMinutes(30);

    private OrderFactory() {
    }

    public static Order createPending(OrderNo orderNo, Long userId, Long companionId, Long studioId,
                                      Long gameId, Long serviceId, FulfillType fulfillType, Long demandId,
                                      String pricingType, int quantity, long unitPrice,
                                      long discountAmount, Long couponId, long pointDeductAmount,
                                      String userRemark, OrderSnapshot snapshot, LocalDateTime now) {
        OrderPricingService.PricingResult pricing = OrderPricingService.calculate(
                quantity, unitPrice, discountAmount, pointDeductAmount);

        OrderItem item = OrderItem.create(serviceId,
                snapshot.getService() == null ? null : snapshot.getService().getServiceTitle(),
                gameId,
                snapshot.getGame() == null ? null : snapshot.getGame().getGameName(),
                pricingType, quantity, unitPrice);

        List<OrderItem> items = new ArrayList<>();
        items.add(item);

        Order order = Order.builder()
                .orderNo(orderNo)
                .userId(userId)
                .companionId(companionId)
                .studioId(studioId)
                .gameId(gameId)
                .serviceId(serviceId)
                .fulfillType(fulfillType)
                .demandId(demandId)
                .status(OrderStatus.CREATED)
                .pricingType(pricingType)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .totalAmount(pricing.totalAmount())
                .discountAmount(discountAmount)
                .couponId(couponId)
                .pointDeductAmount(pointDeductAmount)
                .payAmount(pricing.payAmount())
                .platformFeeRate(OrderPricingService.DEFAULT_PLATFORM_FEE_RATE)
                .platformFee(pricing.platformFee())
                .userRemark(userRemark)
                .expirePayAt(now.plus(PAYMENT_EXPIRE))
                .snapshot(snapshot)
                .items(items)
                .createdAt(now)
                .build();

        order.moveToPendingPayment(OperatorType.USER, userId);
        return order;
    }
}
