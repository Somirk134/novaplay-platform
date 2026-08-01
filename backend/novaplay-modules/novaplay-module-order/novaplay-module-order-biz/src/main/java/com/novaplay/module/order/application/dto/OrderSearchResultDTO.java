package com.novaplay.module.order.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OrderSearchResultDTO {

    private long total;
    private List<OrderListItemDTO> items;
}
