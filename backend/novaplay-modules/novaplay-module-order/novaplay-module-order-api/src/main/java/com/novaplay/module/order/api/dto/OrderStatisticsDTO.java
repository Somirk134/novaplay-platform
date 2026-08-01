package com.novaplay.module.order.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class OrderStatisticsDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long totalCount;
    private long completedCount;
    private long cancelledCount;
    private long totalAmount;
    private long totalPayAmount;
}
