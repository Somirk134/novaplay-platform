package com.novaplay.module.order.domain.repository;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderStatisticsCriteria {

    private Long userId;
    private Long companionId;
    private Long studioId;
}
