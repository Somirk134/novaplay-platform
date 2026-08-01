package com.novaplay.module.payment.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PaymentSearchResultDTO {

    private long total;
    private List<PaymentListItemDTO> items;
}
