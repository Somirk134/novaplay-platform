package com.novaplay.module.order.domain.model;

import com.novaplay.module.order.domain.enums.OperatorType;
import com.novaplay.module.order.domain.enums.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class OrderStatusLog {

    private Long id;
    private Long orderId;
    private OrderStatus fromStatus;
    private OrderStatus toStatus;
    private OperatorType operatorType;
    private Long operatorId;
    private String changeReason;
    private LocalDateTime createdAt;

    public static OrderStatusLog of(Long orderId, OrderStatus from, OrderStatus to,
                                    OperatorType operatorType, Long operatorId, String reason) {
        return OrderStatusLog.builder()
                .orderId(orderId)
                .fromStatus(from)
                .toStatus(to)
                .operatorType(operatorType)
                .operatorId(operatorId)
                .changeReason(reason)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
