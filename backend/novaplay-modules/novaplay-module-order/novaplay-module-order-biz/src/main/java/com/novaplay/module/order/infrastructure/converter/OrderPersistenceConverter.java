package com.novaplay.module.order.infrastructure.converter;

import com.novaplay.common.util.JsonUtils;
import com.novaplay.module.order.domain.enums.FulfillType;
import com.novaplay.module.order.domain.enums.OperatorType;
import com.novaplay.module.order.domain.enums.OrderStatus;
import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.OrderItem;
import com.novaplay.module.order.domain.model.OrderStatusLog;
import com.novaplay.module.order.domain.model.vo.OrderNo;
import com.novaplay.module.order.domain.model.vo.OrderSnapshot;
import com.novaplay.module.order.infrastructure.persistence.dataobject.OrderItemDO;
import com.novaplay.module.order.infrastructure.persistence.dataobject.OrderOrderDO;
import com.novaplay.module.order.infrastructure.persistence.dataobject.OrderStatusLogDO;

import java.util.ArrayList;
import java.util.List;

public final class OrderPersistenceConverter {

    private OrderPersistenceConverter() {
    }

    public static Order toOrderDomain(OrderOrderDO d, List<OrderItemDO> items, List<OrderStatusLogDO> logs) {
        OrderSnapshot snapshot = d.getExtJson() == null ? null
                : JsonUtils.fromJson(d.getExtJson(), OrderSnapshot.class);
        List<OrderItem> orderItems = items == null ? List.of() : items.stream()
                .map(OrderPersistenceConverter::toItemDomain).toList();
        List<OrderStatusLog> statusLogs = logs == null ? new ArrayList<>() : logs.stream()
                .map(OrderPersistenceConverter::toStatusLogDomain).toList();
        return Order.builder()
                .id(d.getId())
                .orderNo(OrderNo.of(d.getOrderNo()))
                .userId(d.getUserId())
                .companionId(d.getCompanionId())
                .studioId(d.getStudioId())
                .gameId(d.getGameId())
                .serviceId(d.getServiceId())
                .fulfillType(d.getFulfillType() == null ? null : FulfillType.valueOf(d.getFulfillType()))
                .demandId(d.getDemandId())
                .status(OrderStatus.valueOf(d.getStatus()))
                .pricingType(d.getPricingType())
                .quantity(d.getQuantity())
                .unitPrice(d.getUnitPrice())
                .totalAmount(d.getTotalAmount())
                .discountAmount(d.getDiscountAmount())
                .couponId(d.getCouponId())
                .pointDeductAmount(d.getPointDeductAmount())
                .payAmount(d.getPayAmount())
                .platformFeeRate(d.getPlatformFeeRate())
                .platformFee(d.getPlatformFee())
                .userRemark(d.getUserRemark())
                .rejectReason(d.getRejectReason())
                .paidAt(d.getPaidAt())
                .acceptedAt(d.getAcceptedAt())
                .serviceStartAt(d.getServiceStartAt())
                .serviceEndAt(d.getServiceEndAt())
                .confirmedAt(d.getConfirmedAt())
                .completedAt(d.getCompletedAt())
                .cancelledAt(d.getCancelledAt())
                .expirePayAt(d.getExpirePayAt())
                .expireAcceptAt(d.getExpireAcceptAt())
                .abnormal(Boolean.TRUE.equals(d.getAbnormal()))
                .snapshot(snapshot)
                .items(new ArrayList<>(orderItems))
                .statusLogs(new ArrayList<>(statusLogs))
                .createdAt(d.getCreateTime())
                .build();
    }

    public static OrderOrderDO toOrderDO(Order order) {
        OrderOrderDO d = new OrderOrderDO();
        d.setOrderNo(order.getOrderNo().value());
        d.setUserId(order.getUserId());
        d.setCompanionId(order.getCompanionId());
        d.setStudioId(order.getStudioId());
        d.setGameId(order.getGameId());
        d.setServiceId(order.getServiceId());
        d.setFulfillType(order.getFulfillType() == null ? null : order.getFulfillType().name());
        d.setDemandId(order.getDemandId());
        d.setStatus(order.getStatus().name());
        d.setPricingType(order.getPricingType());
        d.setQuantity(order.getQuantity());
        d.setUnitPrice(order.getUnitPrice());
        d.setTotalAmount(order.getTotalAmount());
        d.setDiscountAmount(order.getDiscountAmount());
        d.setCouponId(order.getCouponId());
        d.setPointDeductAmount(order.getPointDeductAmount());
        d.setPayAmount(order.getPayAmount());
        d.setPlatformFeeRate(order.getPlatformFeeRate());
        d.setPlatformFee(order.getPlatformFee());
        d.setUserRemark(order.getUserRemark());
        d.setRejectReason(order.getRejectReason());
        d.setPaidAt(order.getPaidAt());
        d.setAcceptedAt(order.getAcceptedAt());
        d.setServiceStartAt(order.getServiceStartAt());
        d.setServiceEndAt(order.getServiceEndAt());
        d.setConfirmedAt(order.getConfirmedAt());
        d.setCompletedAt(order.getCompletedAt());
        d.setCancelledAt(order.getCancelledAt());
        d.setExpirePayAt(order.getExpirePayAt());
        d.setExpireAcceptAt(order.getExpireAcceptAt());
        d.setAbnormal(order.isAbnormal());
        d.setExtJson(order.getSnapshot() == null ? null : JsonUtils.toJson(order.getSnapshot()));
        return d;
    }

    public static OrderItem toItemDomain(OrderItemDO d) {
        return OrderItem.builder()
                .id(d.getId())
                .orderId(d.getOrderId())
                .serviceId(d.getServiceId())
                .serviceTitle(d.getServiceTitle())
                .gameId(d.getGameId())
                .gameName(d.getGameName())
                .pricingType(d.getPricingType())
                .quantity(d.getQuantity())
                .unitPrice(d.getUnitPrice())
                .subtotalAmount(d.getSubtotalAmount())
                .build();
    }

    public static OrderItemDO toItemDO(OrderItem item, Long orderId) {
        OrderItemDO d = new OrderItemDO();
        d.setId(item.getId());
        d.setOrderId(orderId);
        d.setServiceId(item.getServiceId());
        d.setServiceTitle(item.getServiceTitle());
        d.setGameId(item.getGameId());
        d.setGameName(item.getGameName());
        d.setPricingType(item.getPricingType());
        d.setQuantity(item.getQuantity());
        d.setUnitPrice(item.getUnitPrice());
        d.setSubtotalAmount(item.getSubtotalAmount());
        return d;
    }

    public static OrderStatusLog toStatusLogDomain(OrderStatusLogDO d) {
        return OrderStatusLog.builder()
                .id(d.getId())
                .orderId(d.getOrderId())
                .fromStatus(d.getFromStatus() == null ? null : OrderStatus.valueOf(d.getFromStatus()))
                .toStatus(d.getToStatus() == null ? null : OrderStatus.valueOf(d.getToStatus()))
                .operatorType(d.getOperatorType() == null ? null : OperatorType.valueOf(d.getOperatorType()))
                .operatorId(d.getOperatorId())
                .changeReason(d.getChangeReason())
                .createdAt(d.getCreateTime())
                .build();
    }

    public static OrderStatusLogDO toStatusLogDO(OrderStatusLog log) {
        OrderStatusLogDO d = new OrderStatusLogDO();
        d.setId(log.getId());
        d.setOrderId(log.getOrderId());
        d.setFromStatus(log.getFromStatus() == null ? null : log.getFromStatus().name());
        d.setToStatus(log.getToStatus() == null ? null : log.getToStatus().name());
        d.setOperatorType(log.getOperatorType() == null ? null : log.getOperatorType().name());
        d.setOperatorId(log.getOperatorId());
        d.setChangeReason(log.getChangeReason());
        return d;
    }
}
