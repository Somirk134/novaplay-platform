package com.novaplay.module.companion.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CompanionApplySearchResultDTO {
    private long total;
    private List<CompanionApplyListItemDTO> items;
}
