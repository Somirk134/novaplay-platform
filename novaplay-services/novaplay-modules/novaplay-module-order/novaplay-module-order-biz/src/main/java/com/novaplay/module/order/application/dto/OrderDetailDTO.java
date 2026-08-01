package com.novaplay.module.order.application.dto;

import com.novaplay.module.order.api.dto.OrderSnapshotDTO;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderDetailDTO {

    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private Long gameId;
    private Long serviceId;
    private String fulfillType;
    private String status;
    private String pricingType;
    private Integer quantity;
    private Long unitPrice;
    private Long totalAmount;
    private Long discountAmount;
    private Long payAmount;
    private Long platformFee;
    private String userRemark;
    private String rejectReason;
    private LocalDateTime paidAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime serviceStartAt;
    private LocalDateTime serviceEndAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime expirePayAt;
    private LocalDateTime expireAcceptAt;
    private LocalDateTime createdAt;
    private OrderSnapshotDTO snapshot;
    private List<OrderStatusLogDTO> statusLogs;
}
