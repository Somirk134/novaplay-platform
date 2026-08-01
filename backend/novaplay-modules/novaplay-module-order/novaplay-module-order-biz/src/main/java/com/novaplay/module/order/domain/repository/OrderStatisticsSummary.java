package com.novaplay.module.order.domain.repository;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderStatisticsSummary {

    private long totalCount;
    private long completedCount;
    private long cancelledCount;
    private long totalAmount;
    private long totalPayAmount;
}
