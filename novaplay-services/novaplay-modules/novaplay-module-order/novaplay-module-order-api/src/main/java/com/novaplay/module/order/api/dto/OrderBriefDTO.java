package com.novaplay.module.order.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class OrderBriefDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private String status;
    private Long payAmount;
    private String gameName;
    private String serviceTitle;
    private LocalDateTime createdAt;
}
