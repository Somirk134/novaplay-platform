package com.novaplay.module.wallet.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class WithdrawSearchResultDTO {
    private long total;
    private List<WithdrawDetailDTO> items;
}
